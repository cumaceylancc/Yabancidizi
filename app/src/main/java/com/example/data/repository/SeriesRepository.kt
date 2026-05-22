package com.example.data.repository

import com.example.data.local.WatchlistDao
import com.example.data.local.WatchedEpisodeDao
import com.example.data.local.WatchlistItem
import com.example.data.local.WatchedEpisodeItem
import com.example.data.model.Series
import com.example.data.model.Season
import com.example.data.model.Episode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SeriesRepository(
    private val watchlistDao: WatchlistDao,
    private val watchedEpisodeDao: WatchedEpisodeDao
) {
    // --- Mock Data: High-Quality TV Series Dataset ---
    val allSeries: List<Series> = listOf(
        Series(
            id = "breaking-bad",
            title = "Breaking Bad",
            originalTitle = "Breaking Bad",
            description = "Sıradan bir lise kimya öğretmeni olan Walter White, ileri derece akciğer kanseri olduğunu öğrenir. Geride kalan ailesinin geçimini güvence altına almak için eski öğrencisi Jesse Pinkman ile bir araya gelerek metamfetamin üretip satmaya karar verir. Bu tehlikeli karar, onun suç dünyasının zirvesine tırmandığı gerilim dolu bir dönüşüme yol açacaktır.",
            posterUrl = "https://images.unsplash.com/photo-1542204172-e7052809a520?q=80&w=600&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1514306191717-452ec28c7814?q=80&w=1200&auto=format&fit=crop",
            rating = 9.5,
            year = 2008,
            genres = listOf("Suç", "Dram", "Gerilim"),
            creator = "Vince Gilligan",
            cast = listOf("Bryan Cranston", "Aaron Paul", "Anna Gunn", "Bob Odenkirk"),
            status = "Tamamlandı",
            seasons = listOf(
                Season(
                    seasonNumber = 1,
                    episodes = listOf(
                        Episode(1, "Pilot", "Kanser olduğunu öğrenen kimya hocası Walter, eski öğrencisi Jesse ile uyuşturucu imalatı işine girer.", 58, "https://yabancidizi.life/watch/breaking-bad-1x1"),
                        Episode(2, "Cat's in the Bag...", "İlk aşçılık deneyimlerinin korkunç sonuçlarıyla yüzleşen Walt ve Jesse, cesetleri yok etmeye çalışır.", 48, "https://yabancidizi.life/watch/breaking-bad-1x2"),
                        Episode(3, "...And the Bag's in the River", "Walter, rehin tuttuğu uyuşturucu satıcısını öldürüp öldürmeme konusunda ahlaki bir ikileme düşer.", 48, "https://yabancidizi.life/watch/breaking-bad-1x3"),
                        Episode(4, "Cancer Man", "Walter ailesine kanser olduğunu açıklar. DEA ise bölgedeki yeni saf uyuşturucuyu araştırmaktadır.", 48, "https://yabancidizi.life/watch/breaking-bad-1x4"),
                        Episode(5, "Gray Matter", "Walter, eski ortaklarının tedavi masraflarını ödeme teklifini gururuna yediremeyip reddeder.", 48, "https://yabancidizi.life/watch/breaking-bad-1x5")
                    )
                ),
                Season(
                    seasonNumber = 2,
                    episodes = listOf(
                        Episode(1, "Seven Thirty-Seven", "Tuco'nun tehlikeli yapısıyla karşılaşan Walter ve Jesse, kendilerini koruma yolları ararlar.", 47, "https://yabancidizi.life/watch/breaking-bad-2x1"),
                        Episode(2, "Grilled", "Tuco tarafından kaçırılan Walter ve Jesse, kırsalda mahsur kalır ve hayatta kalma savaşı verir.", 48, "https://yabancidizi.life/watch/breaking-bad-2x2")
                    )
                )
            )
        ),
        Series(
            id = "stranger-things",
            title = "Stranger Things",
            originalTitle = "Stranger Things",
            description = "Indiana eyaletinin ufak, sakin bir kasabası olan Hawkins'te 12 yaşında bir çocuk olan Will Byers gizemli bir şekilde kaybolur. Aile, polis şefi ve Will'in arkadaşları gerçeği ararken, gizli devlet deneylerini, doğaüstü boyutları ve doğaüstü güçlere sahip 'Eleven' adındaki olağanüstü küçük bir kızı içeren ürkütücü bir komplo ağının içine çekilirler.",
            posterUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?q=80&w=600&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?q=80&w=1200&auto=format&fit=crop",
            rating = 8.7,
            year = 2016,
            genres = listOf("Bilim Kurgu", "Gizem", "Dram", "Fantastik"),
            creator = "The Duffer Brothers",
            cast = listOf("Millie Bobby Brown", "Finn Wolfhard", "Winona Ryder", "David Harbour"),
            status = "Devam Ediyor",
            seasons = listOf(
                Season(
                    seasonNumber = 1,
                    episodes = listOf(
                        Episode(1, "Will Byers'ın Kayboluşu", "Dungeons & Dragons oyunundan dönen Will Byers yolda garip bir yaratıkla karşılaşır ve ortadan kaybolur.", 48, "https://yabancidizi.life/watch/stranger-things-1x1"),
                        Episode(2, "Akçaağaç Caddesindeki Kaçık", "Will'in arkadaşları ormanda gizemli, saçları kazıtılmış bir kızla karşılaşır. Kasaba halkı ise aramaya katılır.", 55, "https://yabancidizi.life/watch/stranger-things-1x2"),
                        Episode(3, "Kutsal Işıklar", "Joyce, Will'in kendisiyle elektrik akımları ve yılbaşı ışıkları üzerinden iletişim kurduğuna ikna olur.", 51, "https://yabancidizi.life/watch/stranger-things-1x3"),
                        Episode(4, "Ceset", "Will'in barajda bulunduğu haberi herkesi sarsar ancak en yakın arkadaşları onun hala yaşadığına inanır.", 50, "https://yabancidizi.life/watch/stranger-things-1x4")
                    )
                )
            )
        ),
        Series(
            id = "wednesday",
            title = "Wednesday",
            originalTitle = "Wednesday",
            description = "Addams Ailesi'nin zeki ve alaycı kızı Wednesday, amansız bir okul hayatının ve karmaşık ergenlik döneminin ortasında, yeni okulu Nevermore Akademisi'nde ardı ardına işlenen cinayet vakalarını canavarın kimliğini ifşa etmek için incelemektedir. Aynı zamanda 25 yıl önce ebeveynlerinin adının karıştığı gizemli bir doğaüstü olayı da çözmeye çalışır.",
            posterUrl = "https://images.unsplash.com/photo-1601513525393-039382f73868?q=80&w=600&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?q=80&w=1200&auto=format&fit=crop",
            rating = 8.1,
            year = 2022,
            genres = listOf("Gizem", "Komedi", "Fantastik", "Dram"),
            creator = "Alfred Gough, Miles Millar",
            cast = listOf("Jenna Ortega", "Gwendoline Christie", "Emma Myers", "Hunter Doohan"),
            status = "Devam Ediyor",
            seasons = listOf(
                Season(
                    seasonNumber = 1,
                    episodes = listOf(
                        Episode(1, "Çarşamba Günü Doğanların Derdi Çoktur", "Wednesday Addams, aşırı şakalarından dolayı lisesinden atılır ve ucube gençlerin okulu Nevermore'a gönderilir.", 59, "https://yabancidizi.life/watch/wednesday-1x1"),
                        Episode(2, "Yalnız Başına Gelen En Mutsuz Bölüm", "Şerif, Wednesday'i kasabadaki ölümcül saldırılar konusunda sorgular. Wednesday ise akademide gizemli bir cemiyeti keşfeder.", 48, "https://yabancidizi.life/watch/wednesday-1x2"),
                        Episode(3, "Dost mu Düşman mı?", "Wednesday, kasaba festivalinde eski tarihlere dayanan Nevermore kurucusunun kara sırlarına ulaşır.", 47, "https://yabancidizi.life/watch/wednesday-1x3")
                    )
                )
            )
        ),
        Series(
            id = "the-last-of-us",
            title = "The Last of Us",
            originalTitle = "The Last of Us",
            description = "Ölümcül bir mantar salgınının medeniyeti yok etmesinden 20 yıl sonra hayatta kalan, geçmişte acı kayıplar vermiş Joel, insanlık için aşı anahtarı olabilecek bağışıklığa sahip 14 yaşındaki Ellie'yi baskıcı bir karantina bölgesinden yasa dışı yollarla kaçırmak üzere kiralanır. İkilinin çıktığı yolculuk, acımasız ve duygusal bir hayatta kalma mücadelesine dönüşecektir.",
            posterUrl = "https://images.unsplash.com/photo-1594909122845-11baa439b7bf?q=80&w=600&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1448375240586-882707db888b?q=80&w=1200&auto=format&fit=crop",
            rating = 8.8,
            year = 2023,
            genres = listOf("Aksiyon", "Dram", "Macera", "Kıyamet Sonrası"),
            creator = "Craig Mazin, Neil Druckmann",
            cast = listOf("Pedro Pascal", "Bella Ramsey", "Gabriel Luna"),
            status = "Devam Ediyor",
            seasons = listOf(
                Season(
                    seasonNumber = 1,
                    episodes = listOf(
                        Episode(1, "Karanlıkta Kaybolduğunda", "2003 yılında aniden başlayan salgın Joel'ün dünyasını yıkar. 20 yıl sonra, askerileştirilmiş Boston bölgesinde yeni bir misyon edinir.", 81, "https://yabancidizi.life/watch/the-last-of-us-1x1"),
                        Episode(2, "Enfekte", "Joel, Tess ve Ellie, harabeye dönmüş Boston şehir merkezinden geçerken salgının feci mutasyonlarıyla karşılaşır.", 52, "https://yabancidizi.life/watch/the-last-of-us-1x2"),
                        Episode(3, "Uzun Uzun Süre", "Yalnız yaşayan hazırlıklı Bill, sığınağına sızan Frank adındaki yabancıya yardım eli uzatır ve hayatı tamamen değişir.", 75, "https://yabancidizi.life/watch/the-last-of-us-1x3")
                    )
                )
            )
        ),
        Series(
            id = "dark",
            title = "Dark",
            originalTitle = "Dark",
            description = "Almanya'nın Winden kasabasında kaybolan iki çocuk, kasabanın kasvetli ormanlarında saklı gizemleri açığa çıkarır. Dört ailenin üç nesildir devam eden karmaşık ilişkilerini barındıran bu olay, zaman kavramının büküldüğü ve kaderin amansızca aynı döngüyü tekrarladığı bir zaman girdabını başlatacaktır.",
            posterUrl = "https://images.unsplash.com/photo-1509248961158-e54f6934749c?q=80&w=600&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1475274047050-1d0c0975c63e?q=80&w=1200&auto=format&fit=crop",
            rating = 8.8,
            year = 2017,
            genres = listOf("Gizem", "Bilim Kurgu", "Dram", "Gerilim"),
            creator = "Baran bo Odar, Jantje Friese",
            cast = listOf("Louis Hofmann", "Maja Schöne", "Lisa Vicari", "Oliver Masucci"),
            status = "Tamamlandı",
            seasons = listOf(
                Season(
                    seasonNumber = 1,
                    episodes = listOf(
                        Episode(1, "Sır", "2019 yılında nükleer santral yakınındaki bir mağara ağzında oynayan çocuklardan biri kaybolunca, geçmiş günlerin hayaletleri uyanır.", 47, "https://yabancidizi.life/watch/dark-1x1"),
                        Episode(2, "Yalanlar", "Polis şefi Ulrich kaybolan oğlunu ararken nükleer tesiste şüpheli durumlar keşfeder. Ormanda ise deforme cesetler bulunur.", 44, "https://yabancidizi.life/watch/dark-1x2"),
                        Episode(3, "Geçmiş mi, Gelecek mi?", "Winden'da 1986 yılına gidilir. Genç Ulrich ve ormanda elektrik kesilmelerinden kaygılanan halk geçmişi şekillendirmektedir.", 46, "https://yabancidizi.life/watch/dark-1x3")
                    )
                )
            )
        ),
        Series(
            id = "game-of-thrones",
            title = "Game of Thrones",
            originalTitle = "Game of Thrones",
            description = "Westeros kıtasının uçsuz bucaksız topraklarında yaşayan yedi soylu hanedanlık, efsanevi Demir Taht'ı ele geçirip tüm krallığı yönetmek için acımasız entrikalar, ittifaklar ve savaşların içine atılırlar. Bir yanda taht kavgaları sürerken, diğer yanda Kıştepesi sınırlarının ardındaki devasa duvarın gerisinde unutulmuş karanlık yaratıklar yüzyıllar sonra tekrar uyanmaktadır.",
            posterUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?q=80&w=600&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?q=80&w=1200&auto=format&fit=crop",
            rating = 9.2,
            year = 2011,
            genres = listOf("Fantastik", "Eski Çağ", "Dram", "Politik"),
            creator = "David Benioff, D. B. Weiss",
            cast = listOf("Emilia Clarke", "Kit Harington", "Peter Dinklage", "Lena Headey"),
            status = "Tamamlandı",
            seasons = listOf(
                Season(
                    seasonNumber = 1,
                    episodes = listOf(
                        Episode(1, "Winter Is Coming", "Kral Robert Baratheon, eski dostu Ned Stark'a el olması için teklifte bulunmak üzere Kışyarını ziyaret eder.", 62, "https://yabancidizi.life/watch/game-of-thrones-1x1"),
                        Episode(2, "The Kingsroad", "Lannister hanedanının entrikalarından endişe eden Ned, kızları Ariya ve Sansa ile birlikte Kral Limanı'na gitmek üzere yola çıkar.", 56, "https://yabancidizi.life/watch/game-of-thrones-1x2"),
                        Episode(3, "Lord Snow", "Duvar'a gönderilen Jon Snow, Gece Nöbetçileri'nin sefaletini ve kardeşlerinin zorlu yapısını tecrübe eder.", 58, "https://yabancidizi.life/watch/game-of-thrones-1x3")
                    )
                )
            )
        ),
        Series(
            id = "sherlock",
            title = "Sherlock",
            originalTitle = "Sherlock",
            description = "Sir Arthur Conan Doyle'un ünlü dedektif hikayeleri, 21. yüzyıl Londra'sına uyarlanıyor. Eksantrik ve dahi dedektif Sherlock Holmes ile Afganistan savaşından gazi olarak dönen arkadaşı Dr. John Watson, akıllı telefonlar, internet ve yüksek teknoloji kullanarak polisi çaresiz bırakan karmaşık cinayet vakalarını ve ölümcül suç dehası Moriarty'yi dize getirmek için mücadele ederler.",
            posterUrl = "https://images.unsplash.com/photo-1509248961158-e54f6934749c?q=80&w=600&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1475274047050-1d0c0975c63e?q=80&w=1200&auto=format&fit=crop",
            rating = 9.1,
            year = 2010,
            genres = listOf("Suç", "Dram", "Gizem"),
            creator = "Steven Moffat, Mark Gatiss",
            cast = listOf("Benedict Cumberbatch", "Martin Freeman", "Rupert Graves"),
            status = "Tamamlandı",
            seasons = listOf(
                Season(
                    seasonNumber = 1,
                    episodes = listOf(
                        Episode(1, "A Study in Pink", "Sherlock Holmes ve John Watson ev arkadaşı olur. Birlikte, kurbanlarının intihar süsü verilerek zehirlendiği esrarengiz davayı araştırırlar.", 88, "https://yabancidizi.life/watch/sherlock-1x1"),
                        Episode(2, "The Blind Banker", "Sherlock, Londra'daki antika dükkanlarında bulunan sembollerle kodlanmış banka cinayetleri şebekesini deşifre eder.", 89, "https://yabancidizi.life/watch/sherlock-1x2")
                    )
                )
            )
        )
    )

    // --- Search & Filters ---
    fun searchSeries(query: String, genre: String? = null): List<Series> {
        return allSeries.filter { series ->
            val matchesQuery = query.isEmpty() ||
                    series.title.contains(query, ignoreCase = true) ||
                    series.originalTitle.contains(query, ignoreCase = true) ||
                    series.description.contains(query, ignoreCase = true)
            
            val matchesGenre = genre == null || genre == "Hepsi" ||
                    series.genres.contains(genre)
            
            matchesQuery && matchesGenre
        }
    }

    fun getSeriesById(id: String): Series? {
        return allSeries.find { it.id == id }
    }

    fun getAllGenres(): List<String> {
        return listOf("Hepsi") + allSeries.flatMap { it.genres }.distinct().sorted()
    }

    // --- Watchlist DB Operations ---
    val watchlistItems: Flow<List<WatchlistItem>> = watchlistDao.getAllWatchlist()

    suspend fun toggleFavorite(series: Series, isFav: Boolean) {
        if (isFav) {
            watchlistDao.insertWatchlist(
                WatchlistItem(
                    seriesId = series.id,
                    title = series.title,
                    posterUrl = series.posterUrl,
                    rating = series.rating,
                    year = series.year,
                    genresString = series.genres.joinToString(",")
                )
            )
        } else {
            watchlistDao.deleteWatchlistById(series.id)
        }
    }

    fun isFavorite(seriesId: String): Flow<Boolean> {
        return watchlistDao.isFavorite(seriesId)
    }

    // --- Watched Episodes DB Operations ---
    fun getWatchedEpisodesForSeries(seriesId: String): Flow<List<WatchedEpisodeItem>> {
        return watchedEpisodeDao.getWatchedEpisodesForSeries(seriesId)
    }

    suspend fun toggleEpisodeWatched(seriesId: String, seasonNumber: Int, episodeNumber: Int, isWatched: Boolean) {
        if (isWatched) {
            watchedEpisodeDao.insertWatchedEpisode(
                WatchedEpisodeItem(
                    seriesId = seriesId,
                    seasonNumber = seasonNumber,
                    episodeNumber = episodeNumber
                )
            )
        } else {
            watchedEpisodeDao.deleteWatchedEpisode(seriesId, seasonNumber, episodeNumber)
        }
    }

    fun isEpisodeWatched(seriesId: String, seasonNumber: Int, episodeNumber: Int): Flow<Boolean> {
        return watchedEpisodeDao.isEpisodeWatched(seriesId, seasonNumber, episodeNumber)
    }

    val allWatchedEpisodes: Flow<List<WatchedEpisodeItem>> = watchedEpisodeDao.getAllWatched()
}
