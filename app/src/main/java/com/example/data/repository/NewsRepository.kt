package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.NewsEntity
import com.example.data.model.NewsItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class NewsRepository(context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val dao = db.newsDao()

    // 1. Initial Mock Premium News List
    private val mockNewsList = listOf(
        NewsItem(
            id = "ai-1",
            category = "Yapay Zeka",
            title = "Milli Yapay Zeka Modeli 'Gelecek-X' Küresel Arenada Tanıtıldı",
            summary = "Türkiye'nin yerli imkanlarla geliştirdiği 100 milyar parametreli Türkçe dil modeli 'Gelecek-X', akıl yürütme becerilerinde dünya standartlarını aştı.",
            content = "Türkiye Yapay Zeka Enstitüsü ve yerli yazılımcıların ortak çalışmasıyla hayata geçirilen 'Gelecek-X' büyük dil modeli, Ankara'da düzenlenen görkemli bir lansmanla duyuruldu. Türkçe dil yapısına tamamen hakim olan ve kültürel kodları anlayan model, 100 milyar aktif parametreye sahip. Yapılan kıyaslama testlerinde (benchmarks), model akıl yürütme, kod yazma ve matematiksel çıkarımlarda küresel rakipleriyle kafa kafaya yarışıyor.\n\nGelecek-X'in en büyük avantajı, sunucu tarafında veri güvenliğini tamamen yerli bulut altyapısında saklaması. Eğitim sürecinde milyonlarca akademik makale, tarihi arşiv, edebi eser ve güncel Türkçe veri kümesi kullanıldı. Eğitim süreci tamamen çevreci, yenilenebilir enerji kullanan veri merkezlerinde gerçekleştirildi.\n\nİlk etapta yerli kamu kurumları ve bankaların kullanımına sunulacak olan model, yakında tüm girişimciler ve bağımsız yazılımcılar için API entegrasyonuna açılacak. Model, haber yazımından hukuki metin analizlerine kadar geniş bir yelpazede hizmet sunacak.",
            imageUrl = "https://images.unsplash.com/photo-1677442136019-21780efad99a?q=80&w=1000",
            publishedAt = "10 dakika önce",
            author = "Yusuf Kaan",
            readingTime = 3,
            viewCount = 12430,
            source = "Gelecek Haber AI Lab",
            isBreaking = true
        ),
        NewsItem(
            id = "savunma-1",
            category = "Savunma",
            title = "Milli Muharip Uçak KAAN, Son Test Uçuşunda Ses Hızını Aşarak Rekor Kırdı",
            summary = "Milli savunma sanayiinin göz bebeği KAAN, 5. nesil avcı uçağı kriterlerini yerine getirerek ses üstü uçuş testini başarıyla tamamladı.",
            content = "Türk Havacılık ve Uzay Sanayii (TUSAŞ) tarafından geliştirilen Milli Muharip Uçak KAAN, bugün sabah saatlerinde Mürted Hava Meydanı'ndan havalanarak kritik bir aşamayı daha geride bıraktı. Havada 1 saat 20 dakika kalan KAAN, planlanan yüksek hızlı uçuş profilini uygulayarak ses hızını (Mach 1.2) sarsıntısız bir şekilde aşmayı başardı.\n\nUçuş esnasında yerli aviyonik sistemler, radar emici gövde mukavemeti ve motor performansı tam not aldı. Yerli radar sistemi ASELSAN MURAD AESA'nın entegre çalıştığı uçuş, yer istasyonundaki yüzlerce mühendis tarafından saniye saniye takip edildi.\n\nSavunma Sanayii Başkanlığı'ndan yapılan açıklamada, KAAN'ın 2028 yılında Hava Kuvvetleri envanterine girmesinin hedeflendiği ve seri üretim hattının tam kapasite çalışmaya başladığı belirtildi. KAAN, radara yakalanmayan gövdesi, akıllı mühimmat taşıma kapasitesi ve yapay zeka destekli otopilot savaş asistanıyla dünyanın en gelişmiş uçakları arasında yer alıyor.",
            imageUrl = "https://images.unsplash.com/photo-1544620347-c4fd4a3d5957?q=80&w=1000",
            publishedAt = "25 dakika önce",
            author = "Ayşe Şen",
            readingTime = 4,
            viewCount = 28540,
            source = "Gelecek Haber Savunma",
            isBreaking = true
        ),
        NewsItem(
            id = "ekonomi-1",
            category = "Ekonomi",
            title = "Merkez Bankası Dijital Türk Lirası 'Dijital-TL' Faz-2 Çalışmalarını Tamamladı",
            summary = "Merkez Bankası, blokzincir tabanlı yerli dijital para çalışmalarında Faz-2'yi tamamlayarak akıllı sözleşme entegrasyonuna başladı.",
            content = "Türkiye Cumhuriyet Merkez Bankası (TCMB), blokzincir teknolojisi üzerinde çalışan Dijital Türk Lirası projesinde ikinci aşamanın başarıyla bittiğini duyurdu. Yeni aşamada, Dijital-TL akıllı sözleşmelerle uyumlu hale getirildi. Bu sayede vergi ödemeleri, şartlı para transferleri ve otomatik harcamalar gibi finansal süreçler tamamen programlanabilir hale geliyor.\n\nDijital Türk Lirası, mevcut geleneksel para sistemine alternatif değil, onu destekleyen son teknoloji bir altyapı olarak kurgulandı. İşlemler anlık olarak gerçekleşiyor ve aracı banka maliyetlerini sıfıra indiriyor. Ayrıca offline ödeme (internet olmadan ödeme) özelliği sayesinde afet durumlarında bile cep telefonları üzerinden güvenle transfer yapılabilecek.\n\nFinans çevreleri, Dijital-TL'nin kayıt dışı ekonomiyi tamamen bitireceğini ve para politikalarının anlık veri analizleriyle çok daha hassas yönetilebileceğini vurguluyor. Gelecek yıldan itibaren pilot şehirlerde halka açık denemelere başlanacak.",
            imageUrl = "https://images.unsplash.com/photo-1621761191319-c6fb62004040?q=80&w=1000",
            publishedAt = "1 saat önce",
            author = "Cemil Yıldız",
            readingTime = 3,
            viewCount = 18210,
            source = "Gelecek Haber Finans",
            isBreaking = false
        ),
        NewsItem(
            id = "uzay-1",
            category = "Uzay",
            title = "Mars'ta Sıvı Halde Tuzlu Su Gölleri Tespit Edildi: Canlılık İzi Yakın",
            summary = "NASA'nın Mars yörüngesindeki uyduları ve Perseverance keşif aracı, kızıl gezegenin güney kutbu altında geniş tuzlu su rezervleri keşfetti.",
            content = "Gökbilim dünyasını sarsan keşif, bugün prestijli bilim dergisi Nature'da yayınlandı. Bilim insanları, Mars'ın güney kutbunda buz tabakasının yaklaşık 1.5 kilometre altında sıvı halde su barındıran geniş göller saptadı. Su göllerinin donmamasının sebebinin, aşırı yüksek tuz oranı ve yeraltı jeotermal sıcaklıkları olduğu belirtiliyor.\n\nPerseverance keşif aracının radar taramalarından ve uydulardan alınan elektromanyetik sinyallerden elde edilen veriler, göllerin mikrobiyal yaşam barındırma potansiyelinin son derece yüksek olduğunu gösteriyor. Su örnekleri doğrudan incelenemese de, önümüzdeki yıllarda bu bölgeye özel sondaj robotlarının gönderilmesi planlanıyor.\n\nBu keşif, insanlığın Mars'ta kalıcı üsler kurma hayalini gerçeğe yaklaştırıyor. Zira su, sadece yaşamsal faaliyetler için değil, aynı zamanda roket yakıtı üretmek için de hayati öneme sahip.",
            imageUrl = "https://images.unsplash.com/photo-1614728894747-a83421e2b9c9?q=80&w=1000",
            publishedAt = "2 saat önce",
            author = "Doç. Dr. Selen Ak",
            readingTime = 5,
            viewCount = 9450,
            source = "Gelecek Haber Bilim",
            isBreaking = false
        ),
        NewsItem(
            id = "teknoloji-1",
            category = "Teknoloji",
            title = "Kuantum Bilgisayarlar Evlerde mi? Yeni Oda Sıcaklığı Çipi Devrimi",
            summary = "Fizikçiler, süperiletkenlik koşulu aramayan ve oda sıcaklığında kararlı çalışabilen ilk kuantum mikroçipini üretmeyi başardı.",
            content = "Bugüne kadar kuantum bilgisayarlar, mutlak sıfıra (-273 derece) yakın dondurucu devasa soğutma tanklarına ihtiyaç duyuyordu. Ancak bugün silikon vadisinde faaliyet gösteren bir girişim, sıradan cep telefonlarında bile çalışabilecek oda sıcaklığında kararlı kuantum işlemcisini ürettiğini bildirdi.\n\nYeni çip, ışık fotonlarını yönlendiren nanoteknolojik kristaller kullanıyor. Bu sayede kuantum bitleri (qubit) oda sıcaklığında saniyeler boyunca kararlı kalabiliyor. Bu süre, karmaşık şifreleme algoritmalarını çözmek, moleküler ilaç tasarımları yapmak ve yapay zeka modellerini eğitmek için fazlasıyla yeterli.\n\nTeknoloji devleri şimdiden bu çiplerin patentini almak için sıraya girdi. Gelecek on yılda, cebimizdeki telefonların süper bilgisayar gücüne kavuşacağı tahmin ediliyor.",
            imageUrl = "https://images.unsplash.com/photo-1635070041078-e363dbe005cb?q=80&w=1000",
            publishedAt = "3 saat önce",
            author = "Murat Can",
            readingTime = 3,
            viewCount = 7430,
            source = "Gelecek Haber Bilim",
            isBreaking = false
        ),
        NewsItem(
            id = "kripto-1",
            category = "Kripto",
            title = "Bitcoin 180.000 Dolar Barajını Aşarak Tarihi Rekorunu Tazeledi",
            summary = "Küresel kurumsal fonların spot ETF'ler üzerinden alımları hızlandırmasıyla Bitcoin, tüm zamanların en yüksek seviyesine ulaştı.",
            content = "Kripto para piyasalarında boğa rallisi tam gaz devam ediyor. Spot Bitcoin ETF'lerine akan milyarlarca dolarlık kurumsal fon akışı, Bitcoin fiyatını benzeri görülmemiş bir zirveye taşıdı. Bitcoin bugün akşam saatlerinde %8.4 yükseliş kaydederek 180.250 dolara ulaştı.\n\nAnalistler, halving sonrasındaki arz daralmasının ve küresel enflasyondan kaçan sermayenin kriptoya yönelmesinin bu hareketi desteklediğini söylüyor. Ethereum da bu harekete eşlik ederek 8.500 doları zorluyor.\n\nPiyasa uzmanları yatırımcıları ani düzeltmelere karşı uyarırken, bazı finans devleri yıl sonu hedeflerini 250.000 dolara revize etmeye başladı bile. Kripto paralar artık küresel finansın ayrılmaz bir parçası olarak kabul görüyor.",
            imageUrl = "https://images.unsplash.com/photo-1516245834210-c4c142787335?q=80&w=1000",
            publishedAt = "4 saat önce",
            author = "Hakan Kaya",
            readingTime = 3,
            viewCount = 22400,
            source = "Gelecek Haber Finans",
            isBreaking = false
        )
    )

    // Helper to map DB entities to domain NewsItem
    private fun mapToDomain(entity: NewsEntity): NewsItem {
        return NewsItem(
            id = entity.id,
            category = entity.category,
            title = entity.title,
            summary = entity.summary,
            content = entity.content,
            imageUrl = entity.imageUrl,
            videoUrl = entity.videoUrl,
            publishedAt = entity.publishedAt,
            author = entity.author,
            readingTime = entity.readingTime,
            viewCount = entity.viewCount,
            source = entity.source,
            isBreaking = entity.isBreaking,
            isSaved = entity.isSaved,
            isFavorite = entity.isFavorite,
            isRead = entity.isRead
        )
    }

    private fun mapToEntity(item: NewsItem): NewsEntity {
        return NewsEntity(
            id = item.id,
            category = item.category,
            title = item.title,
            summary = item.summary,
            content = item.content,
            imageUrl = item.imageUrl,
            videoUrl = item.videoUrl,
            publishedAt = item.publishedAt,
            author = item.author,
            readingTime = item.readingTime,
            viewCount = item.viewCount,
            source = item.source,
            isBreaking = item.isBreaking,
            isSaved = item.isSaved,
            isFavorite = item.isFavorite,
            isRead = item.isRead
        )
    }

    // 2. Fetch all news flow (Merging mock memory state with local saved state)
    fun getNewsFlow(): Flow<List<NewsItem>> {
        return dao.getAllSavedNews().map { entities ->
            val savedMap = entities.associateBy { it.id }
            mockNewsList.map { mock ->
                val saved = savedMap[mock.id]
                if (saved != null) {
                    mock.copy(
                        isSaved = saved.isSaved,
                        isFavorite = saved.isFavorite,
                        isRead = saved.isRead
                    )
                } else {
                    mock
                }
            }
        }
    }

    // 3. Favorites Flow
    fun getFavoritesFlow(): Flow<List<NewsItem>> {
        return dao.getFavoriteNews().map { entities ->
            entities.map { mapToDomain(it) }
        }
    }

    // 4. Saved Flow (for offline reading)
    fun getSavedFlow(): Flow<List<NewsItem>> {
        return dao.getSavedNews().map { entities ->
            entities.map { mapToDomain(it) }
        }
    }

    // 5. Reading History Flow
    fun getHistoryFlow(): Flow<List<NewsItem>> {
        return dao.getReadingHistory().map { entities ->
            entities.map { mapToDomain(it) }
        }
    }

    // Toggle saved offline status
    suspend fun toggleSaved(newsItem: NewsItem) {
        val current = dao.getNewsById(newsItem.id)
        if (current == null) {
            val newEntity = mapToEntity(newsItem.copy(isSaved = true))
            dao.insertNews(newEntity)
        } else {
            val updated = current.copy(isSaved = !current.isSaved)
            if (!updated.isSaved && !updated.isFavorite && !updated.isRead) {
                dao.deleteNewsById(newsItem.id)
            } else {
                dao.updateNews(updated)
            }
        }
    }

    // Toggle favorite status
    suspend fun toggleFavorite(newsItem: NewsItem) {
        val current = dao.getNewsById(newsItem.id)
        if (current == null) {
            val newEntity = mapToEntity(newsItem.copy(isFavorite = true))
            dao.insertNews(newEntity)
        } else {
            val updated = current.copy(isFavorite = !current.isFavorite)
            if (!updated.isSaved && !updated.isFavorite && !updated.isRead) {
                dao.deleteNewsById(newsItem.id)
            } else {
                dao.updateNews(updated)
            }
        }
    }

    // Mark as Read (Add to history)
    suspend fun markAsRead(newsItem: NewsItem) {
        val current = dao.getNewsById(newsItem.id)
        if (current == null) {
            val newEntity = mapToEntity(newsItem.copy(isRead = true, viewCount = newsItem.viewCount + 1))
            dao.insertNews(newEntity)
        } else {
            if (!current.isRead) {
                val updated = current.copy(isRead = true, viewCount = current.viewCount + 1)
                dao.updateNews(updated)
            }
        }
    }
}
