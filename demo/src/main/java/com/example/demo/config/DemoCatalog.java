package com.example.demo.config;
import com.example.demo.model.*;
import com.example.demo.service.CatalogService;
import java.time.LocalDate;
import java.math.BigDecimal;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
@Component @ConditionalOnProperty(name="app.demo-data.enabled",havingValue="true")
public class DemoCatalog implements ApplicationRunner {
 private final CatalogService catalog;
 public DemoCatalog(CatalogService catalog){this.catalog=catalog;}
 @Override @Transactional public void run(ApplicationArguments args){
  if(!catalog.listResorts("").isEmpty()||!catalog.listTours("").isEmpty())return;
  add("Наодинці з Доломітами","Італія","Гори","mountains","32900.00",35,6,
   "Озера бірюзового кольору, хвойні стежки та вершини, які хочеться розглядати без кінця. Ця подорож — для тих, хто любить свіже повітря та неквапливий ритм.\n\nУ програмі — прогулянки біля озера Браєс, панорамні маршрути й вільний день для власних відкриттів. Проживання в невеликому гірському готелі та наземні переїзди за маршрутом включені. Переліт, харчування та страхування оплачуються окремо.");
  add("Балі: острів неквапливості","Індонезія","Море","bali","45900.00",42,9,
   "Зелені тераси, ранковий океан і кілька днів без звичного поспіху. Познайомтеся з островом через його природу та невеликі місцеві маршрути.\n\nУ програмі — Убуд, рисові тераси й відпочинок на узбережжі. Проживання та трансфери за маршрутом включені. Міжнародний переліт, харчування, візові збори та страхування оплачуються окремо.");
  add("Каппадокія на світанку","Туреччина","Природа","cappadocia","24900.00",49,4,
   "Кам’яні долини, печерні готелі та небо над Каппадокією в перших променях сонця. Коротка подорож із великим відчуттям нового.\n\nУ програмі — піші прогулянки долинами та знайомство з Гьореме. Проживання й наземні трансфери включені. Політ на повітряній кулі — окрема опція, яка залежить від погоди; переліт і харчування оплачуються окремо.");
  add("Ісландія: інша планета","Ісландія","Природа","iceland","62900.00",56,7,
   "Чорні пляжі, водоспади та широкі дороги серед вулканічних краєвидів. Невелика група й час, щоб зупинитися там, де особливо красиво.\n\nУ програмі — південне узбережжя та природні маршрути. Проживання і транспорт за маршрутом включені. Переліт, харчування, відвідування платних термальних комплексів та страхування оплачуються окремо.");
  add("Неквапливі дні на Амальфі","Італія","Море","coast","38900.00",63,6,
   "Кольорові будинки над морем, прогулянки вузькими вуличками та тепле світло узбережжя. Маршрут із балансом нових вражень і вільного часу.\n\nУ програмі — Амальфі, Позітано та прогулянки біля моря. Проживання й переїзди за маршрутом включені. Переліт, харчування та страхування оплачуються окремо.");
  add("Карпати: ближче до природи","Україна","Гори","carpathians","12900.00",28,4,
   "Ранок із краєвидом на гори, лісові стежки та вечори в затишній садибі. Невелика подорож, для якої не потрібно їхати далеко.\n\nУ програмі — прогулянки доступними гірськими маршрутами та вільний час. Проживання і трансфери від місця збору включені. Дорога до місця збору, харчування та страхування оплачуються окремо.");
 }
 private void add(String name,String destination,String category,String image,String price,int offset,int days,String description){
  catalog.addResort(new Resort(0,name,destination,category,new BigDecimal("4.5")));
  int resort=catalog.listResorts(name).getFirst().getId();
  Tour tour=new Tour(0,name,new BigDecimal(price),LocalDate.now().plusDays(offset),LocalDate.now().plusDays(offset+days-1),resort);
  tour.setDescription(description);tour.setCategory(category);tour.setImageKey(image);tour.setPublished(true);tour.setDemo(true);tour.setCapacity(12);catalog.addTour(tour);
  catalog.addService(new com.example.demo.model.Service(0,"Проживання та трансфери","Проживання та наземні переїзди за програмою подорожі",resort));
 }
}

