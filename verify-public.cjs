// End-to-end checks against the local Java app and its real MySQL database.
// Creates only uniquely named test records and removes those records in finally.
const fs=require('node:fs');
const path=require('node:path');
const {randomUUID}=require('node:crypto');
const {spawnSync}=require('node:child_process');
const root=__dirname;
const base=process.env.VERIFY_BASE_URL||'http://localhost:8088';
if(!/^http:\/\/(localhost|127\.0\.0\.1):8088$/.test(base))throw Error('This verifier is restricted to the local Docker application.');
const settings=Object.fromEntries(fs.readFileSync(path.join(root,'.env'),'utf8').split(/\r?\n/).filter(l=>l.includes('=')).map(l=>[l.slice(0,l.indexOf('=')),l.slice(l.indexOf('=')+1)]));
const prefix='verify-'+randomUUID().slice(0,12);
const emails=[prefix+'-one@example.test',prefix+'-two@example.test'];
const password='Test-only-password-42';
const checks=[];
let resortId=0,tourId=0;
function check(label,condition){checks.push({check:label,passed:!!condition});if(!condition)throw Error(label);console.log('PASS '+label);}
class Client {
 constructor(){this.cookies=new Map();}
 async request(url,method='GET',data){
  const options={method,redirect:'manual',headers:{Cookie:[...this.cookies].map(([k,v])=>k+'='+v).join('; '),...(data?{'Content-Type':'application/x-www-form-urlencoded'}:{})},body:data?new URLSearchParams(data):undefined};
  let response;
  for(let attempt=0;attempt<3;attempt++){
   try { response=await fetch(base+url,{...options,signal:AbortSignal.timeout(30000)});break; }
   catch(error){if(method!=='GET'||attempt===2)throw error;await new Promise(resolve=>setTimeout(resolve,500));}
  }
  for(const c of response.headers.getSetCookie()){const part=c.split(';')[0],at=part.indexOf('=');this.cookies.set(part.slice(0,at),part.slice(at+1));}
  return {status:response.status,html:await response.text(),location:response.headers.get('location')||''};
 }
 async post(url,data,page){const p=await this.request(page);const token=/name="_csrf"[^>]*value="([^"]+)"/.exec(p.html)?.[1];if(!token)throw Error('No CSRF token on '+page+' (HTTP '+p.status+')');return this.request(url,'POST',{...data,_csrf:token});}
 async login(username,pw){const p=await this.post('/login',{username,password:pw},'/login');check('login '+(username==='admin'?'admin':'customer'),p.status===302&&!p.location.includes('error'));}
}
const admin=new Client(),one=new Client(),two=new Client(),guest=new Client();
async function findAdminId(section,name){const page=await admin.request('/admin/'+section+'/search?keyword='+encodeURIComponent(name));const id=new RegExp('href="/admin/'+section+'\\?edit=(\\d+)"').exec(page.html)?.[1];if(!id)throw Error('Cannot find '+section+' record');return Number(id);}
function docker(args,input){const result=spawnSync('docker',args,{cwd:root,input,encoding:'utf8',timeout:120000});if(result.status!==0)throw Error('Docker command failed: '+(result.stderr||result.stdout));return result.stdout;}
async function run(){
 try {
  for(const url of ['/','/tours','/destinations','/about','/register','/login']){const p=await guest.request(url);check('public page '+url,p.status===200&&!p.html.includes('Панель адміністратора'));}
  const catalog=await guest.request('/tours');check('six demo tours are visible',(catalog.html.match(/class="tour-card reveal"/g)||[]).length>=6);
  const filtered=await guest.request('/tours?category='+encodeURIComponent('Море'));check('category filter returns sea tours',filtered.status===200&&filtered.html.includes('Балі: острів неквапливості')&&!filtered.html.includes('Наодинці з Доломітами'));
  check('anonymous admin access blocked',(await guest.request('/admin/tours')).status===302);
  check('registration CSRF required',(await guest.request('/register','POST',{displayName:'test'})).status===403);
  const bad=await guest.post('/register',{displayName:' ',email:'invalid',password:'short',confirmPassword:'different'},'/register');check('invalid registration rejected',bad.status===200&&bad.html.includes('Паролі не збігаються'));
  for(const [index,client]of[[0,one],[1,two]]){
   const response=await client.post('/register',{displayName:'Проверка '+(index+1),email:emails[index],password,confirmPassword:password,role:'ADMIN'},'/register');check('customer registration '+(index+1),response.status===302&&response.location.endsWith('/login?registered'));
   await client.login(emails[index],password);
  }
  check('customer cannot access administration',(await one.request('/admin/bookings')).status===403);
  const duplicate=await guest.post('/register',{displayName:'Another',email:emails[0].toUpperCase(),password,confirmPassword:password},'/register');check('duplicate email rejected',duplicate.status===200&&duplicate.html.includes('вже зареєстровано'));
  await admin.login(settings.APP_ADMIN_USER,settings.APP_ADMIN_PASSWORD);
  const r=await admin.post('/admin/resorts/add',{name:prefix+'-resort',location:'Тестовое направление',type:'Гори',rating:'4.5'},'/admin/resorts');check('admin creates resort',r.status===302);resortId=await findAdminId('resorts',prefix+'-resort');
  const start=new Date(Date.now()+1000*60*60*24*45).toISOString().slice(0,10),end=new Date(Date.now()+1000*60*60*24*48).toISOString().slice(0,10);
  const tourData={name:prefix+'-tour',price:'1234.50',startDate:start,endDate:end,resortId:String(resortId),description:'Проверочный маршрут',category:'Гори',imageKey:'mountains',capacity:'1',published:'true'};
  const t=await admin.post('/admin/tours/add',tourData,'/admin/tours');check('admin publishes tour',t.status===302);tourId=await findAdminId('tours',prefix+'-tour');
  const detail=await guest.request('/tours/'+tourId);check('published tour detail visible',detail.status===200&&detail.html.includes(prefix+'-tour'));
  check('booking requires login',(await guest.request('/tours/'+tourId+'/book')).status===302);
  const checkout=await one.request('/tours/'+tourId+'/book');check('customer checkout renders',checkout.status===200&&checkout.html.includes('Надіслати заявку'));
  const tooMany=await one.post('/tours/'+tourId+'/book',{guests:'2',contactInfo:emails[0]},'/tours/'+tourId+'/book');check('capacity enforced',tooMany.status===409);
  const booked=await one.post('/tours/'+tourId+'/book',{guests:'1',contactInfo:emails[0],note:'<script>unsafe</script>',customerId:'99999',totalPrice:'0',status:'CONFIRMED'},'/tours/'+tourId+'/book');check('customer reservation succeeds',booked.status===302&&booked.location.endsWith('/account'));
  let account=await one.request('/account');const bookingId=Number(/data-booking-id="(\d+)"/.exec(account.html)?.[1]);check('own booking visible',bookingId>0&&account.html.includes(prefix+'-tour'));
  check('server price and pending status preserved',account.html.includes('1 234,50 грн')&&account.html.includes('Очікує підтвердження'));check('booking note escaped',!account.html.includes('<script>unsafe</script>')&&account.html.includes('&lt;script&gt;'));
  check('other user cannot see booking',!(await two.request('/account')).html.includes(prefix+'-tour'));
  check('other user cannot cancel booking',(await two.post('/account/bookings/'+bookingId+'/cancel',{},'/account')).status===404);
  check('duplicate booking rejected',(await one.post('/tours/'+tourId+'/book',{guests:'1',contactInfo:emails[0]},'/tours/'+tourId+'/book')).status===409);
  check('second user cannot overbook',(await two.post('/tours/'+tourId+'/book',{guests:'1',contactInfo:emails[1]},'/tours/'+tourId+'/book')).status===409);
  const confirm=await admin.post('/admin/bookings/update',{id:String(bookingId),touristName:'Проверка 1',contactInfo:emails[0],tourId:String(tourId),status:'CONFIRMED',guests:'1',customerId:'99999',totalPrice:'0'},'/admin/bookings');check('administrator confirms customer booking',confirm.status===302);
  check('confirmation visible to owner',(await one.request('/account')).html.includes('Підтверджено'));
  check('owner can cancel',(await one.post('/account/bookings/'+bookingId+'/cancel',{},'/account')).status===302);
  check('cancellation appears in history',(await one.request('/account')).html.includes('Скасовано'));
  check('cancellation releases seat',(await two.post('/tours/'+tourId+'/book',{guests:'1',contactInfo:emails[1]},'/tours/'+tourId+'/book')).status===302);
  // A real restart proves customer accounts and bookings are not kept only in JVM memory.
  docker(['compose','restart','app']);docker(['compose','up','-d','--wait','--wait-timeout','90']);
  let ready=false;for(let i=0;i<20;i++){try{const p=await guest.request('/actuator/health');if(p.status===200&&p.html.includes('UP')){ready=true;break;}}catch{}await new Promise(resolve=>setTimeout(resolve,500));}if(!ready)throw Error('Application did not recover after restart');
  await two.login(emails[1],password);check('customer account and booking survive restart',(await two.request('/account')).html.includes(prefix+'-tour'));
  console.log('All public application checks passed.');
 } finally {
  if(!/^verify-[a-f0-9-]+$/.test(prefix))throw Error('Unsafe cleanup prefix');
  const sql=`DELETE FROM Bookings WHERE CustomerID IN (SELECT CustomerID FROM Customers WHERE Email IN ('${emails[0]}','${emails[1]}'));\nDELETE FROM Customers WHERE Email IN ('${emails[0]}','${emails[1]}');\n`+(tourId?`DELETE FROM Tours WHERE TourID=${tourId} AND Name='${prefix}-tour';\n`:'')+(resortId?`DELETE FROM Resorts WHERE ResortID=${resortId} AND Name='${prefix}-resort';\n`:'');
  try{docker(['compose','exec','-T','db','sh','-c','MYSQL_PWD="$MYSQL_PASSWORD" mysql -u "$MYSQL_USER" -D resorts'],sql);checks.push({check:'remove disposable test accounts and records',passed:true});}catch(error){checks.push({check:'cleanup',passed:false});console.error(error.message);}
  fs.writeFileSync(path.join(root,'public-verification.json'),JSON.stringify({checkedAt:new Date().toISOString(),checks},null,2));
 }
 check('all checks passed',checks.every(c=>c.passed));
 console.log('Completed '+checks.length+' live checks.');
}
run().catch(error=>{console.error('FAIL '+error.message);process.exitCode=1;});
