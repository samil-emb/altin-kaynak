package com.example.altin_kaynak.data.english

data class TenseExample(val en: String, val tr: String)

data class Tense(
    val name: String,
    val turkishName: String,
    val group: String,
    val usage: List<String>,
    val positive: String,
    val negative: String,
    val question: String,
    val signalWords: List<String>,
    val examples: List<TenseExample>,
    val tip: String? = null
)

// 12 İngilizce tense — uygulamanın içinde, internetsiz çalışır
val TENSES = listOf(
    Tense(
        name = "Simple Present",
        turkishName = "Geniş Zaman",
        group = "Present",
        usage = listOf(
            "Alışkanlıklar ve düzenli tekrarlanan eylemler",
            "Genel gerçekler ve bilimsel doğrular",
            "Tarifeler ve programlar (otobüs, ders saati vb.)"
        ),
        positive = "Subject + V1 (he/she/it → V1 + -s/-es)",
        negative = "Subject + don't / doesn't + V1",
        question = "Do / Does + subject + V1 ?",
        signalWords = listOf("always", "usually", "often", "sometimes", "rarely", "never", "every day", "on Mondays"),
        examples = listOf(
            TenseExample("I drink coffee every morning.", "Her sabah kahve içerim."),
            TenseExample("She works at a bank.", "O bir bankada çalışır."),
            TenseExample("Water boils at 100 degrees.", "Su 100 derecede kaynar."),
            TenseExample("They don't live in Ankara.", "Onlar Ankara'da yaşamazlar."),
            TenseExample("Does he play football?", "O futbol oynar mı?")
        ),
        tip = "He/she/it ile fiile -s eklenir; olumsuz ve soruda -s düşer, doesn't/does'a geçer: She doesn't work."
    ),
    Tense(
        name = "Present Continuous",
        turkishName = "Şimdiki Zaman",
        group = "Present",
        usage = listOf(
            "Şu anda, konuşma anında olan eylemler",
            "Bu aralar süren geçici durumlar",
            "Önceden ayarlanmış yakın gelecek planları"
        ),
        positive = "Subject + am / is / are + V-ing",
        negative = "Subject + am not / isn't / aren't + V-ing",
        question = "Am / Is / Are + subject + V-ing ?",
        signalWords = listOf("now", "right now", "at the moment", "currently", "these days", "this week", "Look!", "Listen!"),
        examples = listOf(
            TenseExample("I am reading a book now.", "Şu an bir kitap okuyorum."),
            TenseExample("She is studying for her exams this week.", "Bu hafta sınavlarına çalışıyor."),
            TenseExample("We are meeting Ali tomorrow.", "Yarın Ali ile buluşuyoruz."),
            TenseExample("He isn't watching TV.", "O televizyon izlemiyor."),
            TenseExample("Are you listening to me?", "Beni dinliyor musun?")
        ),
        tip = "know, like, love, want, need, believe gibi durum fiilleri genelde -ing almaz: I know him (I am knowing ✗)."
    ),
    Tense(
        name = "Present Perfect",
        turkishName = "Yakın Geçmiş Zaman (-dı / -mış, etkisi süren)",
        group = "Present",
        usage = listOf(
            "Zamanı belli olmayan geçmiş deneyimler",
            "Geçmişte olup sonucu şimdiyi etkileyen eylemler",
            "Geçmişte başlayıp hâlâ devam eden durumlar (for / since ile)"
        ),
        positive = "Subject + have / has + V3",
        negative = "Subject + haven't / hasn't + V3",
        question = "Have / Has + subject + V3 ?",
        signalWords = listOf("just", "already", "yet", "ever", "never", "for", "since", "so far", "recently", "lately"),
        examples = listOf(
            TenseExample("I have visited London twice.", "Londra'yı iki kez ziyaret ettim."),
            TenseExample("She has just finished her homework.", "Ödevini az önce bitirdi."),
            TenseExample("We have lived here since 2015.", "2015'ten beri burada yaşıyoruz."),
            TenseExample("They haven't eaten yet.", "Henüz yemek yemediler."),
            TenseExample("Have you ever been to Japan?", "Hiç Japonya'ya gittin mi?")
        ),
        tip = "Belirli geçmiş zaman ifadeleriyle (yesterday, last year, in 2020) kullanılmaz; onlar için Simple Past kullanılır."
    ),
    Tense(
        name = "Present Perfect Continuous",
        turkishName = "Süregelen Yakın Geçmiş (-dır ...-iyor)",
        group = "Present",
        usage = listOf(
            "Geçmişte başlayıp hâlâ devam eden eylemin süresini vurgulamak",
            "Az önce bitmiş ve izi/etkisi görünen eylemler"
        ),
        positive = "Subject + have / has been + V-ing",
        negative = "Subject + haven't / hasn't been + V-ing",
        question = "Have / Has + subject + been + V-ing ?",
        signalWords = listOf("for", "since", "all day", "all morning", "how long", "lately", "recently"),
        examples = listOf(
            TenseExample("I have been waiting for two hours.", "İki saattir bekliyorum."),
            TenseExample("She has been learning English since January.", "Ocak'tan beri İngilizce öğreniyor."),
            TenseExample("It has been raining all day.", "Bütün gün yağmur yağıyor."),
            TenseExample("You look tired. Have you been working?", "Yorgun görünüyorsun. Çalışıyor muydun?"),
            TenseExample("How long have you been living here?", "Ne zamandır burada yaşıyorsun?")
        ),
        tip = "Present Perfect sonucu (ne kadar yapıldı), Present Perfect Continuous süreci (ne kadar süredir) vurgular."
    ),
    Tense(
        name = "Simple Past",
        turkishName = "Di'li Geçmiş Zaman",
        group = "Past",
        usage = listOf(
            "Geçmişte belirli bir zamanda olup bitmiş eylemler",
            "Geçmişte art arda olan olaylar",
            "Geçmişteki alışkanlıklar"
        ),
        positive = "Subject + V2 (düzenli fiillerde V1 + -ed)",
        negative = "Subject + didn't + V1",
        question = "Did + subject + V1 ?",
        signalWords = listOf("yesterday", "last week", "last year", "ago", "in 2020", "when", "then"),
        examples = listOf(
            TenseExample("I watched a film yesterday.", "Dün bir film izledim."),
            TenseExample("She went to Izmir last summer.", "Geçen yaz İzmir'e gitti."),
            TenseExample("We met three years ago.", "Üç yıl önce tanıştık."),
            TenseExample("He didn't call me.", "Beni aramadı."),
            TenseExample("Did you see the match?", "Maçı gördün mü?")
        ),
        tip = "Düzensiz fiillerin V2 hâlleri ezberlenmeli: go → went, see → saw, buy → bought. Olumsuz ve soruda fiil V1'e döner."
    ),
    Tense(
        name = "Past Continuous",
        turkishName = "Şimdiki Zamanın Hikâyesi (-iyordu)",
        group = "Past",
        usage = listOf(
            "Geçmişte belirli bir anda sürmekte olan eylemler",
            "Başka bir eylemle kesilen geçmiş eylemler (when / while)",
            "Geçmişte aynı anda süren iki eylem"
        ),
        positive = "Subject + was / were + V-ing",
        negative = "Subject + wasn't / weren't + V-ing",
        question = "Was / Were + subject + V-ing ?",
        signalWords = listOf("while", "when", "at 8 pm yesterday", "all evening", "at that time"),
        examples = listOf(
            TenseExample("I was sleeping at midnight.", "Gece yarısı uyuyordum."),
            TenseExample("She was cooking when I arrived.", "Ben geldiğimde yemek pişiriyordu."),
            TenseExample("While he was driving, it started to rain.", "O araba sürerken yağmur başladı."),
            TenseExample("They weren't listening.", "Dinlemiyorlardı."),
            TenseExample("What were you doing at 9 o'clock?", "Saat 9'da ne yapıyordun?")
        ),
        tip = "Uzun süren eylem Past Continuous, onu kesen kısa eylem Simple Past olur: I was reading when the phone rang."
    ),
    Tense(
        name = "Past Perfect",
        turkishName = "Miş'li Geçmişin Hikâyesi (-mıştı)",
        group = "Past",
        usage = listOf(
            "Geçmişteki bir olaydan daha önce olmuş eylemler",
            "Geçmişteki iki olaydan hangisinin önce olduğunu belirtmek"
        ),
        positive = "Subject + had + V3",
        negative = "Subject + hadn't + V3",
        question = "Had + subject + V3 ?",
        signalWords = listOf("before", "after", "already", "by the time", "when", "until"),
        examples = listOf(
            TenseExample("When I arrived, the film had started.", "Ben vardığımda film başlamıştı."),
            TenseExample("She had already eaten before we came.", "Biz gelmeden önce o zaten yemişti."),
            TenseExample("By the time he called, I had left.", "O aradığında ben çıkmıştım."),
            TenseExample("They hadn't seen the sea before.", "Daha önce denizi görmemişlerdi."),
            TenseExample("Had you finished your work?", "İşini bitirmiş miydin?")
        ),
        tip = "Önce olan olay Past Perfect, sonra olan Simple Past ile anlatılır."
    ),
    Tense(
        name = "Past Perfect Continuous",
        turkishName = "Süregelen Geçmişin Hikâyesi (-dır ...-iyordu)",
        group = "Past",
        usage = listOf(
            "Geçmişteki bir andan önce bir süredir devam etmekte olan eylemler",
            "Geçmişteki bir durumun sebebini açıklamak"
        ),
        positive = "Subject + had been + V-ing",
        negative = "Subject + hadn't been + V-ing",
        question = "Had + subject + been + V-ing ?",
        signalWords = listOf("for", "since", "before", "by the time", "how long", "all day"),
        examples = listOf(
            TenseExample("I had been waiting for an hour when the bus came.", "Otobüs geldiğinde bir saattir bekliyordum."),
            TenseExample("She was tired because she had been working all day.", "Bütün gün çalışmış olduğu için yorgundu."),
            TenseExample("They had been living there for ten years before they moved.", "Taşınmadan önce on yıldır orada yaşıyorlardı."),
            TenseExample("He hadn't been sleeping well.", "Bir süredir iyi uyumuyordu."),
            TenseExample("How long had you been studying?", "Ne zamandır çalışıyordun?")
        )
    ),
    Tense(
        name = "Simple Future (will)",
        turkishName = "Gelecek Zaman (-ecek)",
        group = "Future",
        usage = listOf(
            "Konuşma anında verilen kararlar",
            "Tahminler ve fikirler",
            "Söz verme, teklif ve rica"
        ),
        positive = "Subject + will + V1",
        negative = "Subject + won't (will not) + V1",
        question = "Will + subject + V1 ?",
        signalWords = listOf("tomorrow", "next week", "soon", "in the future", "I think", "probably", "maybe"),
        examples = listOf(
            TenseExample("I'm thirsty. I will get some water.", "Susadım. Biraz su alacağım."),
            TenseExample("I think it will rain tomorrow.", "Bence yarın yağmur yağacak."),
            TenseExample("I will help you with your homework.", "Ödevinde sana yardım edeceğim."),
            TenseExample("She won't come to the party.", "Partiye gelmeyecek."),
            TenseExample("Will you open the window, please?", "Pencereyi açar mısın lütfen?")
        ),
        tip = "Önceden planlanmış niyetler ve kanıta dayalı tahminler için 'be going to' kullanılır: I'm going to visit my aunt this weekend. / Look at the clouds! It's going to rain."
    ),
    Tense(
        name = "Future Continuous",
        turkishName = "Gelecekte Süreklilik (-iyor olacak)",
        group = "Future",
        usage = listOf(
            "Gelecekte belirli bir anda sürmekte olacak eylemler",
            "Normal akışında zaten olacak gelecek eylemler"
        ),
        positive = "Subject + will be + V-ing",
        negative = "Subject + won't be + V-ing",
        question = "Will + subject + be + V-ing ?",
        signalWords = listOf("at this time tomorrow", "at 5 pm tomorrow", "this time next week", "all day tomorrow"),
        examples = listOf(
            TenseExample("This time tomorrow I will be flying to Paris.", "Yarın bu saatte Paris'e uçuyor olacağım."),
            TenseExample("At 8 pm she will be watching the match.", "Akşam 8'de maçı izliyor olacak."),
            TenseExample("We will be working all day tomorrow.", "Yarın bütün gün çalışıyor olacağız."),
            TenseExample("He won't be using the car tonight.", "Bu akşam arabayı kullanıyor olmayacak."),
            TenseExample("Will you be coming to the meeting?", "Toplantıya geliyor olacak mısın?")
        )
    ),
    Tense(
        name = "Future Perfect",
        turkishName = "Gelecekte Tamamlanmışlık (-miş olacak)",
        group = "Future",
        usage = listOf(
            "Gelecekte belirli bir zamandan önce tamamlanmış olacak eylemler"
        ),
        positive = "Subject + will have + V3",
        negative = "Subject + won't have + V3",
        question = "Will + subject + have + V3 ?",
        signalWords = listOf("by", "by then", "by the time", "by next year", "by 2030", "before"),
        examples = listOf(
            TenseExample("I will have finished the report by Friday.", "Cumaya kadar raporu bitirmiş olacağım."),
            TenseExample("By next year she will have graduated.", "Gelecek yıla kadar mezun olmuş olacak."),
            TenseExample("By the time you arrive, we will have eaten.", "Sen gelene kadar biz yemiş olacağız."),
            TenseExample("They won't have left by 6.", "Saat 6'ya kadar ayrılmış olmayacaklar."),
            TenseExample("Will you have done it by tomorrow?", "Yarına kadar onu yapmış olacak mısın?")
        )
    ),
    Tense(
        name = "Future Perfect Continuous",
        turkishName = "Gelecekte Süregelen Tamamlanmışlık (-dır ...-iyor olacak)",
        group = "Future",
        usage = listOf(
            "Gelecekteki bir ana kadar bir eylemin ne kadar süredir devam ediyor olacağını belirtmek"
        ),
        positive = "Subject + will have been + V-ing",
        negative = "Subject + won't have been + V-ing",
        question = "Will + subject + have been + V-ing ?",
        signalWords = listOf("for", "by", "by the time", "by next month", "how long"),
        examples = listOf(
            TenseExample("By June I will have been working here for five years.", "Haziran'da burada beş yıldır çalışıyor olacağım."),
            TenseExample("By the time he arrives, we will have been waiting for an hour.", "O geldiğinde bir saattir bekliyor olacağız."),
            TenseExample("Next month she will have been teaching for 20 years.", "Gelecek ay 20 yıldır öğretmenlik yapıyor olacak."),
            TenseExample("They won't have been living here long.", "Burada uzun süredir yaşıyor olmayacaklar."),
            TenseExample("How long will you have been studying by then?", "O zamana kadar ne kadar süredir çalışıyor olacaksın?")
        ),
        tip = "Günlük konuşmada nadir kullanılır; genelde sürenin vurgulandığı durumlarda karşına çıkar."
    )
)
