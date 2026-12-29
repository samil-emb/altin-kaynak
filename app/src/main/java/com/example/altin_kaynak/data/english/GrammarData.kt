package com.example.altin_kaynak.data.english

data class GrammarItem(val term: String, val turkish: String, val en: String, val tr: String)

data class GrammarSection(val title: String, val items: List<GrammarItem>)

data class GrammarTopic(
    val name: String,
    val turkishName: String,
    val description: String,
    val sections: List<GrammarSection>,
    val tip: String
)

private fun section(title: String, vararg items: GrammarItem) = GrammarSection(title, items.toList())

// Edat, bağlaç, zamir gibi konular — uygulamanın içinde, internetsiz çalışır
val GRAMMAR_TOPICS = listOf(
    GrammarTopic(
        name = "Prepositions",
        turkishName = "Edatlar",
        description = "İsim veya zamirden önce gelir; yer, zaman, yön gibi ilişkileri gösterir. Türkçedeki -de, -den, -e, ile, için gibi eklerin ve kelimelerin işini görür.",
        sections = listOf(
            section(
                "Zaman",
                GrammarItem("at", "-de (saat, belirli an)", "The meeting starts at 9 o'clock.", "Toplantı saat 9'da başlıyor."),
                GrammarItem("on", "-de (gün, tarih)", "I was born on May 5th.", "5 Mayıs'ta doğdum."),
                GrammarItem("in", "-de (ay, yıl, mevsim)", "We go on holiday in July.", "Temmuzda tatile gideriz."),
                GrammarItem("for", "-dır, boyunca (süre)", "I have lived here for ten years.", "On yıldır burada yaşıyorum."),
                GrammarItem("since", "-den beri (başlangıç)", "I have lived here since 2015.", "2015'ten beri burada yaşıyorum."),
                GrammarItem("during", "sırasında", "He slept during the film.", "Film sırasında uyudu."),
                GrammarItem("by", "-e kadar (en geç)", "Finish it by Friday.", "Onu en geç cumaya kadar bitir."),
                GrammarItem("until", "-e kadar (sürekli)", "I will wait until 6.", "Saat 6'ya kadar bekleyeceğim.")
            ),
            section(
                "Yer",
                GrammarItem("in", "içinde", "The keys are in my bag.", "Anahtarlar çantamın içinde."),
                GrammarItem("on", "üstünde (temas var)", "The book is on the table.", "Kitap masanın üstünde."),
                GrammarItem("at", "-de (nokta, konum)", "She is at the bus stop.", "O otobüs durağında."),
                GrammarItem("under", "altında", "The cat is under the chair.", "Kedi sandalyenin altında."),
                GrammarItem("above", "yukarısında (temas yok)", "The plane is above the clouds.", "Uçak bulutların üzerinde."),
                GrammarItem("next to", "yanında", "Sit next to me.", "Yanıma otur."),
                GrammarItem("between", "arasında (iki şey)", "The bank is between the school and the park.", "Banka okulla parkın arasında."),
                GrammarItem("among", "arasında (grup)", "He is popular among his friends.", "Arkadaşları arasında seviliyor."),
                GrammarItem("behind", "arkasında", "The car is behind the house.", "Araba evin arkasında."),
                GrammarItem("in front of", "önünde", "I will meet you in front of the cinema.", "Seninle sinemanın önünde buluşurum.")
            ),
            section(
                "Yön ve hareket",
                GrammarItem("to", "-e, -a", "We are going to Izmir.", "İzmir'e gidiyoruz."),
                GrammarItem("from", "-den, -dan", "She comes from Germany.", "O Almanya'dan geliyor."),
                GrammarItem("into", "içine", "He walked into the room.", "Odanın içine girdi."),
                GrammarItem("out of", "dışına, içinden", "She ran out of the building.", "Binadan dışarı koştu."),
                GrammarItem("through", "içinden geçerek", "The train goes through a tunnel.", "Tren bir tünelden geçiyor."),
                GrammarItem("across", "karşıdan karşıya", "They swam across the river.", "Nehri yüzerek karşıya geçtiler."),
                GrammarItem("along", "boyunca", "We walked along the beach.", "Sahil boyunca yürüdük.")
            ),
            section(
                "Diğer",
                GrammarItem("with", "ile", "I went there with my brother.", "Oraya kardeşimle gittim."),
                GrammarItem("without", "-sız, olmadan", "I drink tea without sugar.", "Çayı şekersiz içerim."),
                GrammarItem("about", "hakkında", "Tell me about your job.", "Bana işin hakkında bilgi ver."),
                GrammarItem("by", "ile (araç), tarafından", "I go to work by bus.", "İşe otobüsle giderim."),
                GrammarItem("despite", "-e rağmen", "We went out despite the rain.", "Yağmura rağmen dışarı çıktık."),
                GrammarItem("because of", "yüzünden", "The match was cancelled because of the snow.", "Maç kar yüzünden iptal edildi.")
            )
        ),
        tip = "Edattan sonra fiil gelirse -ing alır: He left without saying goodbye. (without say ✗)"
    ),
    GrammarTopic(
        name = "Conjunctions",
        turkishName = "Bağlaçlar",
        description = "Kelimeleri veya cümleleri birbirine bağlar.",
        sections = listOf(
            section(
                "Eşit parçaları bağlayanlar",
                GrammarItem("and", "ve", "I bought bread and milk.", "Ekmek ve süt aldım."),
                GrammarItem("but", "ama", "It is small but comfortable.", "Küçük ama rahat."),
                GrammarItem("or", "veya, yoksa", "Do you want tea or coffee?", "Çay mı istersin yoksa kahve mi?"),
                GrammarItem("so", "bu yüzden", "I was tired, so I went to bed.", "Yorgundum, bu yüzden yattım."),
                GrammarItem("yet", "yine de, ama", "He is rich, yet he is unhappy.", "Zengin, yine de mutsuz.")
            ),
            section(
                "Sebep ve amaç",
                GrammarItem("because", "çünkü, -dığı için", "I stayed home because I was ill.", "Hasta olduğum için evde kaldım."),
                GrammarItem("since / as", "-dığı için, madem", "Since it is late, let's go home.", "Madem geç oldu, eve gidelim."),
                GrammarItem("so that", "-sın diye", "Speak slowly so that I can understand.", "Anlayabileyim diye yavaş konuş.")
            ),
            section(
                "Zıtlık",
                GrammarItem("although / though", "-e rağmen", "Although it was cold, we swam.", "Hava soğuk olmasına rağmen yüzdük."),
                GrammarItem("while / whereas", "iken, oysa", "I like tea, while my wife prefers coffee.", "Ben çay severim, eşim ise kahveyi tercih eder.")
            ),
            section(
                "Zaman",
                GrammarItem("when", "-dığında, -ince", "Call me when you arrive.", "Varınca beni ara."),
                GrammarItem("while", "-iken", "She called while I was cooking.", "Ben yemek yaparken aradı."),
                GrammarItem("before", "-meden önce", "Wash your hands before you eat.", "Yemeden önce ellerini yıka."),
                GrammarItem("after", "-dikten sonra", "We left after the film ended.", "Film bittikten sonra çıktık."),
                GrammarItem("until", "-ene kadar", "Wait here until I come back.", "Ben dönene kadar burada bekle."),
                GrammarItem("as soon as", "-er -mez", "I will text you as soon as I land.", "İner inmez sana yazarım.")
            ),
            section(
                "Koşul",
                GrammarItem("if", "eğer, -se", "If it rains, we will stay home.", "Yağmur yağarsa evde kalırız."),
                GrammarItem("unless", "-mezse, -medikçe", "You will be late unless you hurry.", "Acele etmezsen geç kalırsın."),
                GrammarItem("as long as", "-dığı sürece", "You can stay as long as you are quiet.", "Sessiz olduğun sürece kalabilirsin.")
            ),
            section(
                "İkili bağlaçlar",
                GrammarItem("both … and", "hem … hem de", "She speaks both English and French.", "Hem İngilizce hem de Fransızca konuşur."),
                GrammarItem("either … or", "ya … ya da", "We can either walk or take a taxi.", "Ya yürürüz ya da taksiye bineriz."),
                GrammarItem("neither … nor", "ne … ne de", "He drinks neither tea nor coffee.", "Ne çay ne de kahve içer."),
                GrammarItem("not only … but also", "sadece … değil, aynı zamanda", "It is not only cheap but also good.", "Sadece ucuz değil, aynı zamanda iyi.")
            )
        ),
        tip = "Although ve but aynı cümlede kullanılmaz: Although it was cold, we swam. (Although it was cold, but we swam ✗)"
    ),
    GrammarTopic(
        name = "Linking Words",
        turkishName = "Geçiş İfadeleri",
        description = "İki ayrı cümleyi anlamca bağlar. Genelde cümle başında durur ve ardından virgül gelir.",
        sections = listOf(
            section(
                "Zıtlık",
                GrammarItem("however", "ancak, fakat", "The hotel was nice. However, it was expensive.", "Otel güzeldi. Ancak pahalıydı."),
                GrammarItem("nevertheless", "yine de", "It was risky. Nevertheless, she tried.", "Riskliydi. Yine de denedi."),
                GrammarItem("on the other hand", "öte yandan", "City life is fun. On the other hand, it is tiring.", "Şehir hayatı eğlenceli. Öte yandan yorucu.")
            ),
            section(
                "Sonuç",
                GrammarItem("therefore", "bu nedenle", "The road was closed. Therefore, we turned back.", "Yol kapalıydı. Bu nedenle geri döndük."),
                GrammarItem("as a result", "sonuç olarak", "He studied hard. As a result, he passed.", "Çok çalıştı. Sonuç olarak geçti."),
                GrammarItem("otherwise", "yoksa, aksi hâlde", "Leave now. Otherwise, you will miss the bus.", "Şimdi çık. Yoksa otobüsü kaçırırsın.")
            ),
            section(
                "Ekleme ve örnek",
                GrammarItem("moreover", "üstelik", "The flat is big. Moreover, it is cheap.", "Daire büyük. Üstelik ucuz."),
                GrammarItem("in addition", "ayrıca", "We offer breakfast. In addition, parking is free.", "Kahvaltı veriyoruz. Ayrıca otopark ücretsiz."),
                GrammarItem("for example", "örneğin", "I like fruit. For example, I eat apples every day.", "Meyve severim. Örneğin her gün elma yerim.")
            )
        ),
        tip = "however iki cümleyi tek başına virgülle bağlayamaz. Nokta koy ya da but kullan: It was nice, but it was expensive."
    ),
    GrammarTopic(
        name = "Pronouns",
        turkishName = "Zamirler",
        description = "İsmin yerine geçer. Cümledeki görevine göre biçimi değişir.",
        sections = listOf(
            section(
                "Özne ve nesne",
                GrammarItem("I / me", "ben / beni, bana", "I know him and he knows me.", "Ben onu tanıyorum, o da beni tanıyor."),
                GrammarItem("you / you", "sen, siz / seni, sizi", "You are right. I believe you.", "Haklısın. Sana inanıyorum."),
                GrammarItem("he / him", "o / onu, ona (erkek)", "He is my uncle. I love him.", "O benim amcam. Onu severim."),
                GrammarItem("she / her", "o / onu, ona (kadın)", "She is new here. Help her.", "O burada yeni. Ona yardım et."),
                GrammarItem("it / it", "o / onu (nesne, hayvan)", "It is broken. Don't touch it.", "O bozuk. Ona dokunma."),
                GrammarItem("we / us", "biz / bizi, bize", "We are here. Can you see us?", "Buradayız. Bizi görebiliyor musun?"),
                GrammarItem("they / them", "onlar / onları, onlara", "They are late. Call them.", "Geç kaldılar. Onları ara.")
            ),
            section(
                "Sahiplik",
                GrammarItem("my / mine", "benim / benimki", "This is my car. It is mine.", "Bu benim arabam. O benimki."),
                GrammarItem("your / yours", "senin / seninki", "Is this your pen? Is it yours?", "Bu senin kalemin mi? Seninki mi?"),
                GrammarItem("his / his", "onun / onunki (erkek)", "It is his phone, so the charger is his too.", "Telefon onun, yani şarj aleti de onunki."),
                GrammarItem("her / hers", "onun / onunki (kadın)", "That is her bag. It is hers.", "Şu onun çantası. Onunki."),
                GrammarItem("our / ours", "bizim / bizimki", "Our house is old. Ours is the blue one.", "Evimiz eski. Bizimki mavi olan."),
                GrammarItem("their / theirs", "onların / onlarınki", "Their garden is bigger. I like theirs.", "Onların bahçesi daha büyük. Onlarınkini beğeniyorum.")
            ),
            section(
                "Dönüşlü ve işaret",
                GrammarItem("myself, yourself…", "kendim, kendin…", "I made this cake myself.", "Bu keki kendim yaptım."),
                GrammarItem("this / these", "bu / bunlar", "These are my children.", "Bunlar benim çocuklarım."),
                GrammarItem("that / those", "şu, o / şunlar, onlar", "Those are my shoes.", "Şunlar benim ayakkabılarım.")
            ),
            section(
                "Belirsiz",
                GrammarItem("someone / something", "biri / bir şey", "Someone is at the door.", "Kapıda biri var."),
                GrammarItem("anyone / anything", "kimse / hiçbir şey (soru, olumsuz)", "I didn't see anyone.", "Kimseyi görmedim."),
                GrammarItem("nobody / nothing", "hiç kimse / hiçbir şey", "Nobody knows the answer.", "Cevabı hiç kimse bilmiyor."),
                GrammarItem("everyone / everything", "herkes / her şey", "Everyone is ready.", "Herkes hazır.")
            )
        ),
        tip = "its (onun) ile it's (it is) farklıdır: The dog hurt its leg. / It's raining. everyone, someone ve nobody tekil fiil alır: Everyone is here."
    ),
    GrammarTopic(
        name = "Articles",
        turkishName = "Tanımlıklar (a, an, the)",
        description = "İsmin herhangi biri mi yoksa bilinen, belirli biri mi olduğunu gösterir. Türkçede tam karşılığı yoktur.",
        sections = listOf(
            section(
                "Kullanım",
                GrammarItem("a", "bir (ünsüz sesle başlayan tekil isim)", "I saw a dog.", "Bir köpek gördüm."),
                GrammarItem("an", "bir (ünlü sesle başlayan tekil isim)", "She ate an apple.", "Bir elma yedi."),
                GrammarItem("the", "belirli, bilinen isim", "The dog was very big.", "(Bahsettiğim) köpek çok büyüktü."),
                GrammarItem("the + tek olan", "dünyada veya ortamda tek", "The sun is bright today.", "Güneş bugün parlak."),
                GrammarItem("article yok", "genelleme", "Dogs are friendly animals.", "Köpekler cana yakın hayvanlardır."),
                GrammarItem("article yok", "ülke, şehir, öğün, dil", "We had breakfast in Paris.", "Paris'te kahvaltı yaptık.")
            )
        ),
        tip = "Harfe değil sese bakılır: an hour (h okunmaz), a university (\"yu\" diye okunur)."
    ),
    GrammarTopic(
        name = "Adjectives",
        turkishName = "Sıfatlar ve Karşılaştırma",
        description = "İsmi niteler. İsimden önce ya da be, look, feel gibi fiillerden sonra gelir.",
        sections = listOf(
            section(
                "Kullanım yeri",
                GrammarItem("sıfat + isim", "isimden önce", "He has a fast car.", "Hızlı bir arabası var."),
                GrammarItem("be + sıfat", "fiilden sonra", "The soup is hot.", "Çorba sıcak.")
            ),
            section(
                "Karşılaştırma",
                GrammarItem("-er than", "daha (kısa sıfat)", "Ali is taller than me.", "Ali benden daha uzun."),
                GrammarItem("more … than", "daha (uzun sıfat)", "This phone is more expensive than mine.", "Bu telefon benimkinden daha pahalı."),
                GrammarItem("the -est", "en (kısa sıfat)", "It is the oldest house in the street.", "Sokaktaki en eski ev."),
                GrammarItem("the most …", "en (uzun sıfat)", "It is the most beautiful city in Turkey.", "Türkiye'nin en güzel şehri."),
                GrammarItem("as … as", "kadar", "She is as clever as her sister.", "Kız kardeşi kadar zeki."),
                GrammarItem("less … than", "daha az", "This road is less dangerous than the old one.", "Bu yol eskisinden daha az tehlikeli.")
            ),
            section(
                "Düzensizler",
                GrammarItem("good → better → best", "iyi → daha iyi → en iyi", "This is the best day of my life.", "Bu hayatımın en iyi günü."),
                GrammarItem("bad → worse → worst", "kötü → daha kötü → en kötü", "The weather is worse than yesterday.", "Hava dünden daha kötü."),
                GrammarItem("far → further → furthest", "uzak → daha uzak → en uzak", "The station is further than I thought.", "İstasyon düşündüğümden daha uzak.")
            ),
            section(
                "-ed ve -ing",
                GrammarItem("bored", "sıkılmış (hisseden)", "I am bored.", "Sıkıldım."),
                GrammarItem("boring", "sıkıcı (hissettiren)", "The film is boring.", "Film sıkıcı.")
            )
        ),
        tip = "Sıfat çoğul eki almaz: two big houses (bigs ✗). more ile -er birlikte kullanılmaz: more taller ✗"
    ),
    GrammarTopic(
        name = "Adverbs",
        turkishName = "Zarflar",
        description = "Fiili, sıfatı veya başka bir zarfı niteler; nasıl, ne zaman, ne sıklıkla sorularını cevaplar.",
        sections = listOf(
            section(
                "Durum (nasıl?)",
                GrammarItem("quickly", "hızlıca (sıfat + -ly)", "She quickly closed the door.", "Kapıyı hızlıca kapattı."),
                GrammarItem("carefully", "dikkatlice", "Please drive carefully.", "Lütfen dikkatli sür."),
                GrammarItem("well", "iyi (good'un zarfı)", "He speaks English well.", "İngilizceyi iyi konuşur.")
            ),
            section(
                "Sıklık (ne sıklıkla?)",
                GrammarItem("always", "her zaman", "I always get up early.", "Her zaman erken kalkarım."),
                GrammarItem("usually", "genellikle", "We usually eat at home.", "Genellikle evde yeriz."),
                GrammarItem("sometimes", "bazen", "She sometimes works on Sundays.", "Bazen pazar günleri çalışır."),
                GrammarItem("rarely", "nadiren", "He rarely calls me.", "Beni nadiren arar."),
                GrammarItem("never", "asla", "They are never late.", "Asla geç kalmazlar.")
            ),
            section(
                "Derece ve zaman",
                GrammarItem("too", "fazla, gereğinden çok", "This coffee is too hot.", "Bu kahve fazla sıcak."),
                GrammarItem("enough", "yeterince (sıfattan sonra)", "He is old enough to drive.", "Araba kullanacak yaşta."),
                GrammarItem("quite", "oldukça", "The exam was quite easy.", "Sınav oldukça kolaydı."),
                GrammarItem("already", "çoktan, zaten", "I have already eaten.", "Ben çoktan yedim."),
                GrammarItem("still", "hâlâ", "She is still sleeping.", "Hâlâ uyuyor."),
                GrammarItem("yet", "henüz (olumsuz, soru)", "I haven't finished yet.", "Henüz bitirmedim.")
            )
        ),
        tip = "hard \"sıkı, çok\", hardly ise \"neredeyse hiç\" demektir: He works hard. / He hardly works. Sıklık zarfı ana fiilden önce, be fiilinden sonra gelir."
    ),
    GrammarTopic(
        name = "Modal Verbs",
        turkishName = "Kipler (can, must, should…)",
        description = "Ana fiile yetenek, izin, zorunluluk, tavsiye veya olasılık anlamı katar.",
        sections = listOf(
            section(
                "Yetenek ve izin",
                GrammarItem("can", "-ebilmek", "I can swim.", "Yüzebilirim."),
                GrammarItem("could", "-ebiliyordu; kibar rica", "Could you help me?", "Bana yardım edebilir misiniz?"),
                GrammarItem("may", "-ebilir (resmî izin)", "May I come in?", "Girebilir miyim?")
            ),
            section(
                "Zorunluluk ve tavsiye",
                GrammarItem("must", "-meli (güçlü zorunluluk)", "You must wear a seat belt.", "Emniyet kemeri takmalısın."),
                GrammarItem("have to", "-mek zorunda", "I have to work tomorrow.", "Yarın çalışmak zorundayım."),
                GrammarItem("mustn't", "-memeli (yasak)", "You mustn't smoke here.", "Burada sigara içmemelisin, yasak."),
                GrammarItem("don't have to", "-mek zorunda değil", "You don't have to come.", "Gelmek zorunda değilsin."),
                GrammarItem("should", "-se iyi olur (tavsiye)", "You should see a doctor.", "Doktora görünsen iyi olur.")
            ),
            section(
                "Olasılık ve tahmin",
                GrammarItem("might", "-ebilir, belki", "It might rain tonight.", "Bu gece yağmur yağabilir."),
                GrammarItem("must be", "-miş olmalı (güçlü tahmin)", "You must be tired.", "Yorgun olmalısın."),
                GrammarItem("can't be", "olamaz", "That can't be true.", "Bu doğru olamaz.")
            ),
            section(
                "İstek ve varsayım",
                GrammarItem("would", "-erdi, -er miydi", "I would buy it if I had money.", "Param olsa onu alırdım."),
                GrammarItem("would like to", "-mek istemek (kibar)", "I would like to order a pizza.", "Bir pizza sipariş etmek istiyorum.")
            )
        ),
        tip = "Kipten sonra fiil yalın gelir, to ve -s almaz: She can swim. (can to swim ✗, cans ✗) have to ise özneye göre değişir: She has to go."
    ),
    GrammarTopic(
        name = "Quantifiers",
        turkishName = "Miktar Belirten Kelimeler",
        description = "Ne kadar veya kaç tane olduğunu söyler. İsmin sayılabilir olup olmaması önemlidir.",
        sections = listOf(
            section(
                "Sayılabilen isimlerle",
                GrammarItem("many", "çok (soru, olumsuz)", "How many books do you have?", "Kaç kitabın var?"),
                GrammarItem("a few", "birkaç (yeterli)", "I have a few friends here.", "Burada birkaç arkadaşım var."),
                GrammarItem("few", "çok az (yetersiz)", "Few people know this.", "Bunu çok az kişi bilir.")
            ),
            section(
                "Sayılamayan isimlerle",
                GrammarItem("much", "çok (soru, olumsuz)", "I don't have much time.", "Çok zamanım yok."),
                GrammarItem("a little", "biraz (yeterli)", "Add a little salt.", "Biraz tuz ekle."),
                GrammarItem("little", "çok az (yetersiz)", "There is little hope.", "Çok az umut var.")
            ),
            section(
                "İkisiyle de",
                GrammarItem("some", "biraz, birkaç (olumlu, teklif)", "Would you like some water?", "Biraz su ister misin?"),
                GrammarItem("any", "hiç (soru, olumsuz)", "Are there any questions?", "Hiç soru var mı?"),
                GrammarItem("a lot of", "çok, bir sürü", "She has a lot of money.", "Çok parası var."),
                GrammarItem("no", "hiç (olumlu fiille)", "We have no milk.", "Hiç sütümüz yok."),
                GrammarItem("most", "çoğu", "Most people like music.", "Çoğu insan müzik sever."),
                GrammarItem("all", "bütün", "All the shops are closed.", "Bütün dükkânlar kapalı.")
            )
        ),
        tip = "money, information, advice, furniture, bread İngilizcede sayılamaz: much money, some advice (an advice ✗)."
    ),
    GrammarTopic(
        name = "Question Words",
        turkishName = "Soru Kelimeleri",
        description = "Bilgi sorusu kurar. Sıra genelde şöyledir: soru kelimesi + yardımcı fiil + özne + fiil.",
        sections = listOf(
            section(
                "Temel",
                GrammarItem("what", "ne", "What do you do?", "Ne iş yaparsın?"),
                GrammarItem("who", "kim", "Who is that man?", "Şu adam kim?"),
                GrammarItem("where", "nerede, nereye", "Where do you live?", "Nerede yaşıyorsun?"),
                GrammarItem("when", "ne zaman", "When does the film start?", "Film ne zaman başlıyor?"),
                GrammarItem("why", "neden", "Why are you laughing?", "Neden gülüyorsun?"),
                GrammarItem("how", "nasıl", "How did you do it?", "Bunu nasıl yaptın?"),
                GrammarItem("which", "hangi", "Which colour do you prefer?", "Hangi rengi tercih edersin?"),
                GrammarItem("whose", "kimin", "Whose bag is this?", "Bu kimin çantası?")
            ),
            section(
                "how ile kurulanlar",
                GrammarItem("how much", "ne kadar (sayılamayan, fiyat)", "How much is this?", "Bu ne kadar?"),
                GrammarItem("how many", "kaç tane", "How many children do you have?", "Kaç çocuğun var?"),
                GrammarItem("how often", "ne sıklıkla", "How often do you exercise?", "Ne sıklıkla spor yaparsın?"),
                GrammarItem("how long", "ne kadar süre", "How long does it take?", "Ne kadar sürer?"),
                GrammarItem("how far", "ne kadar uzak", "How far is the airport?", "Havaalanı ne kadar uzak?")
            )
        ),
        tip = "who veya what özneyi soruyorsa do/does/did kullanılmaz: Who called you? (Who did call you ✗)"
    )
)
