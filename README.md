# demo-DevOps-project

Docker'da çalışan bir API'den mesaj alan, bu mesajı dosyaya kaydeden ve sonra dosyadan okuyup günlüğe (log) yazan bir **Jenkins** hattı (pipeline).

Hat iki şeyi gösterir: Jenkins'in çalışan bir servisi nasıl kontrol edip ondan veri aldığını ve bir adımda alınan bilginin sonraki adıma nasıl taşındığını.

## Jenkins hattı

1. **Hazırlık:** Ortak yardımcı işlevler `utils/textUtils.groovy` dosyasından yüklenir.
2. **API testi:**
   - `flask_api-container` adlı Docker konteynerinin çalıştığına bakılır; çalışmıyorsa hat hata verip durur.
   - API'ye istek gönderilir, gelen JSON yanıtından `message` alanı alınır.
   - Mesaj `message.txt` dosyasına yazılır.
3. **Günlük:** Mesaj dosyadan okunur ve Jenkins günlüğünde gösterilir.

`Sanity_Test` ve `Test` adımları şimdilik yer tutucudur; yalnız ekrana mesaj yazar.

`SELECT_STAGE` seçeneğiyle hattın hepsi ya da yalnız bir bölümü çalıştırılabilir.

## Çalıştırmak için gerekenler

- Docker komutlarını çalıştırabilen bir Jenkins
- `flask_api-container` adıyla çalışan ve `http://localhost:5000` adresinde şu biçimde yanıt veren bir API:

  ```json
  { "message": "Merhaba" }
  ```

API'nin kodu bu depoda yer almaz; bu biçimde yanıt veren herhangi bir servis kullanılabilir.

## Teknolojiler

Jenkins · Groovy · Docker · Flask (API)

Proje Linux üzerinde geliştirildi.
