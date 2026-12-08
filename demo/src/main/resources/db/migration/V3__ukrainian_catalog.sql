-- Translate controlled categories and unchanged demonstration content only.
UPDATE Tours SET Category=CASE Category WHEN 'Горы' THEN 'Гори' WHEN 'Города' THEN 'Міста' ELSE Category END;
UPDATE Resorts SET Type=CASE Type WHEN 'Горы' THEN 'Гори' WHEN 'Города' THEN 'Міста' ELSE Type END;
ALTER TABLE Tours ALTER COLUMN Category SET DEFAULT 'Гори';
UPDATE Resorts SET Name='Наодинці з Доломітами' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='mountains') AND Name='Наедине с Доломитами';
UPDATE Resorts SET Location='Італія' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='mountains') AND Location='Италия';
UPDATE Services SET Name='Проживання та трансфери' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='mountains') AND Name='Проживание и трансферы';
UPDATE Services SET Description='Проживання та наземні переїзди за програмою подорожі' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='mountains') AND Description='Проживание и наземные переезды по программе путешествия';
UPDATE Tours SET Name='Наодинці з Доломітами' WHERE Demo=TRUE AND ImageKey='mountains' AND Name='Наедине с Доломитами';
UPDATE Tours SET Description='Озера бірюзового кольору, хвойні стежки та вершини, які хочеться розглядати без кінця. Ця подорож — для тих, хто любить свіже повітря та неквапливий ритм.

У програмі — прогулянки біля озера Браєс, панорамні маршрути й вільний день для власних відкриттів. Проживання в невеликому гірському готелі та наземні переїзди за маршрутом включені. Переліт, харчування та страхування оплачуються окремо.' WHERE Demo=TRUE AND ImageKey='mountains' AND Description='Озёра цвета бирюзы, хвойные тропы и вершины, которые хочется рассматривать бесконечно. Это путешествие для тех, кто любит свежий воздух и неспешный ритм.

В программе — прогулки у озера Брайес, панорамные маршруты и свободный день для вашего собственного открытия. Проживание в небольшом горном отеле и наземные переезды по маршруту включены. Перелёт, питание и страховка оплачиваются отдельно.';
UPDATE Resorts SET Name='Балі: острів неквапливості' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='bali') AND Name='Бали: остров замедления';
UPDATE Resorts SET Location='Індонезія' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='bali') AND Location='Индонезия';
UPDATE Services SET Name='Проживання та трансфери' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='bali') AND Name='Проживание и трансферы';
UPDATE Services SET Description='Проживання та наземні переїзди за програмою подорожі' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='bali') AND Description='Проживание и наземные переезды по программе путешествия';
UPDATE Tours SET Name='Балі: острів неквапливості' WHERE Demo=TRUE AND ImageKey='bali' AND Name='Бали: остров замедления';
UPDATE Tours SET Description='Зелені тераси, ранковий океан і кілька днів без звичного поспіху. Познайомтеся з островом через його природу та невеликі місцеві маршрути.

У програмі — Убуд, рисові тераси й відпочинок на узбережжі. Проживання та трансфери за маршрутом включені. Міжнародний переліт, харчування, візові збори та страхування оплачуються окремо.' WHERE Demo=TRUE AND ImageKey='bali' AND Description='Зелёные террасы, утренний океан и несколько дней без привычной спешки. Познакомьтесь с островом через его природу и небольшие местные маршруты.

В программе — Убуд, рисовые террасы и отдых на побережье. Проживание и трансферы по маршруту включены. Международный перелёт, питание, визовые сборы и страховка оплачиваются отдельно.';
UPDATE Resorts SET Name='Каппадокія на світанку' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='cappadocia') AND Name='Каппадокия на рассвете';
UPDATE Resorts SET Location='Туреччина' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='cappadocia') AND Location='Турция';
UPDATE Services SET Name='Проживання та трансфери' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='cappadocia') AND Name='Проживание и трансферы';
UPDATE Services SET Description='Проживання та наземні переїзди за програмою подорожі' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='cappadocia') AND Description='Проживание и наземные переезды по программе путешествия';
UPDATE Tours SET Name='Каппадокія на світанку' WHERE Demo=TRUE AND ImageKey='cappadocia' AND Name='Каппадокия на рассвете';
UPDATE Tours SET Description='Кам’яні долини, печерні готелі та небо над Каппадокією в перших променях сонця. Коротка подорож із великим відчуттям нового.

У програмі — піші прогулянки долинами та знайомство з Гьореме. Проживання й наземні трансфери включені. Політ на повітряній кулі — окрема опція, яка залежить від погоди; переліт і харчування оплачуються окремо.' WHERE Demo=TRUE AND ImageKey='cappadocia' AND Description='Каменные долины, пещерные отели и небо над Каппадокией в первых лучах солнца. Короткое путешествие с большим ощущением нового.

В программе — пешие прогулки по долинам и знакомство с Гёреме. Проживание и наземные трансферы включены. Полёт на воздушном шаре — отдельная опция и зависит от погоды; перелёт и питание оплачиваются отдельно.';
UPDATE Resorts SET Name='Ісландія: інша планета' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='iceland') AND Name='Исландия: другая планета';
UPDATE Resorts SET Location='Ісландія' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='iceland') AND Location='Исландия';
UPDATE Services SET Name='Проживання та трансфери' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='iceland') AND Name='Проживание и трансферы';
UPDATE Services SET Description='Проживання та наземні переїзди за програмою подорожі' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='iceland') AND Description='Проживание и наземные переезды по программе путешествия';
UPDATE Tours SET Name='Ісландія: інша планета' WHERE Demo=TRUE AND ImageKey='iceland' AND Name='Исландия: другая планета';
UPDATE Tours SET Description='Чорні пляжі, водоспади та широкі дороги серед вулканічних краєвидів. Невелика група й час, щоб зупинитися там, де особливо красиво.

У програмі — південне узбережжя та природні маршрути. Проживання і транспорт за маршрутом включені. Переліт, харчування, відвідування платних термальних комплексів та страхування оплачуються окремо.' WHERE Demo=TRUE AND ImageKey='iceland' AND Description='Чёрные пляжи, водопады и широкие дороги между вулканическими пейзажами. Небольшая группа и время, чтобы остановиться там, где особенно красиво.

В программе — южное побережье и природные маршруты. Проживание и транспорт по маршруту включены. Перелёт, питание, посещение платных термальных комплексов и страховка оплачиваются отдельно.';
UPDATE Resorts SET Name='Неквапливі дні на Амальфі' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='coast') AND Name='Медленные дни на Амальфи';
UPDATE Resorts SET Location='Італія' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='coast') AND Location='Италия';
UPDATE Services SET Name='Проживання та трансфери' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='coast') AND Name='Проживание и трансферы';
UPDATE Services SET Description='Проживання та наземні переїзди за програмою подорожі' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='coast') AND Description='Проживание и наземные переезды по программе путешествия';
UPDATE Tours SET Name='Неквапливі дні на Амальфі' WHERE Demo=TRUE AND ImageKey='coast' AND Name='Медленные дни на Амальфи';
UPDATE Tours SET Description='Кольорові будинки над морем, прогулянки вузькими вуличками та тепле світло узбережжя. Маршрут із балансом нових вражень і вільного часу.

У програмі — Амальфі, Позітано та прогулянки біля моря. Проживання й переїзди за маршрутом включені. Переліт, харчування та страхування оплачуються окремо.' WHERE Demo=TRUE AND ImageKey='coast' AND Description='Цветные дома над морем, прогулки по узким улочкам и тёплый свет побережья. Маршрут с балансом новых впечатлений и свободного времени.

В программе — Амальфи, Позитано и прогулки у моря. Проживание и переезды по маршруту включены. Перелёт, питание и страховка оплачиваются отдельно.';
UPDATE Resorts SET Name='Карпати: ближче до природи' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='carpathians') AND Name='Карпаты: ближе к природе';
UPDATE Resorts SET Location='Україна' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='carpathians') AND Location='Украина';
UPDATE Services SET Name='Проживання та трансфери' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='carpathians') AND Name='Проживание и трансферы';
UPDATE Services SET Description='Проживання та наземні переїзди за програмою подорожі' WHERE ResortID IN (SELECT ResortID FROM Tours WHERE Demo=TRUE AND ImageKey='carpathians') AND Description='Проживание и наземные переезды по программе путешествия';
UPDATE Tours SET Name='Карпати: ближче до природи' WHERE Demo=TRUE AND ImageKey='carpathians' AND Name='Карпаты: ближе к природе';
UPDATE Tours SET Description='Ранок із краєвидом на гори, лісові стежки та вечори в затишній садибі. Невелика подорож, для якої не потрібно їхати далеко.

У програмі — прогулянки доступними гірськими маршрутами та вільний час. Проживання і трансфери від місця збору включені. Дорога до місця збору, харчування та страхування оплачуються окремо.' WHERE Demo=TRUE AND ImageKey='carpathians' AND Description='Утро с видом на горы, лесные тропы и вечера в уютной усадьбе. Небольшое путешествие, для которого не нужно уезжать далеко.

В программе — прогулки по доступным горным маршрутам и свободное время. Проживание и трансферы от точки сбора включены. Дорога до точки сбора, питание и страховка оплачиваются отдельно.';
