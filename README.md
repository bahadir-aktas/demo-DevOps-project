# demo-DevOps-project

Docker'da çalışan bir API'den mesaj alan, bu mesajı dosyaya kaydeden ve sonra dosyadan okuyup günlüğe (log) yazan bir **Jenkins** hattı (pipeline).

Hat iki şeyi gösterir: Jenkins'in çalışan bir servisi nasıl kontrol edip ondan veri aldığını ve bir adımda alınan bilginin sonraki adıma nasıl taşındığını.

```
API (Docker konteyneri)  --->  Jenkins: mesajı al  --->  message.txt  --->  Jenkins: oku ve günlüğe yaz
```

## Jenkins hattı

1. **Hazırlık (`Load Utils`):** Ortak yardımcı işlevler `utils/textUtils.groovy` dosyasından yüklenir.
2. **Ön test (`Sanity_Test`):** Şimdilik yer tutucudur, yalnız ekrana mesaj yazar.
3. **API testi (`API_Test`):**
   - `flask_api-container` adlı Docker konteynerinin çalıştığına bakılır; çalışmıyorsa hat hata verip durur.
   - API'ye istek gönderilir, gelen JSON yanıtından `message` alanı alınır.
   - Mesaj `message.txt` dosyasına yazılır.
4. **Test (`Test`):** Şimdilik yer tutucudur, yalnız ekrana mesaj yazar.
5. **Günlük (`Test_Logs`):** Mesaj dosyadan okunur ve Jenkins günlüğünde gösterilir.

### Yalnız bir bölümü çalıştırma

Hat başlatılırken `SELECT_STAGE` seçeneğiyle hangi adımların çalışacağı seçilir:

| Seçenek | Çalışan adımlar |
|---|---|
| `ALL` | Hepsi |
| `Sanity_Test` | Ön test |
| `API_Test` | API testi |
| `Test_Logs` | API testi ve günlük |
| `Test` | Test ve günlük. Mesajı önceki çalıştırmadan kalan dosyadan okur; bu yüzden önce `ALL` ya da `API_Test` bir kez çalışmış olmalıdır |

## Kendi Jenkins'inizde deneme

**Hazırlık**

1. Linux bir makineye [Jenkins](https://www.jenkins.io/doc/book/installing/linux/) ve [Docker](https://docs.docker.com/engine/install/) kurun. Jenkins kurulumunda önerilen eklentileri seçin. Makinede `curl` de kurulu olmalı; hat API'ye onunla istek gönderir.
2. `jenkins` kullanıcısına Docker izni verin ve Jenkins'i yeniden başlatın:

   ```
   sudo usermod -aG docker jenkins
   sudo systemctl restart jenkins
   ```

3. Aynı makinede bir API başlatın. API'nin kodu bu repoda yer almaz; denemek için, verilen metni yanıt olarak döndüren hazır bir imaj kullanılabilir:

   ```
   docker run -d --name flask_api-container -p 5000:5678 hashicorp/http-echo -text='{"message": "Merhaba"}'
   ```

   Kendi API'nizi kullanacaksanız konteynerin adı `flask_api-container` olmalı ve `http://localhost:5000` adresi `{"message": "..."}` biçiminde yanıt vermelidir.

**Hattı çalıştırma**

1. Jenkins'te **New Item** ile "Pipeline" türünde bir iş oluşturun.
2. **Definition** alanında "Pipeline script from SCM", **SCM** alanında "Git" seçin.
3. **Repository URL** alanına `https://github.com/bahadir-aktas/demo-DevOps-project.git` yazıp kaydedin.
4. **Build Now** ile çalıştırın. İlk çalıştırmada bütün adımlar çalışır; sonrakilerde **Build with Parameters** ile bölüm seçebilirsiniz.

Çalıştırmanın **Console Output** sayfasında şu satırlar görünür:

```
API message extracted and saved: Merhaba
Message read from file: Merhaba
```

**Hata durumunu görme**

API'yi durdurup hattı yeniden çalıştırın:

```
docker stop flask_api-container
```

Hat API testinde "Docker container flask_api-container is not running!" hatasıyla durur, sonraki adımlar çalışmaz.

Deneme bitince API konteynerini silmek için:

```
docker rm -f flask_api-container
```

## Dosyalar

| Dosya | Ne işe yarar? |
|---|---|
| `Jenkinsfile` | Hattın adımları |
| `utils/textUtils.groovy` | JSON'dan mesajı alan, dosyaya yazan ve dosyadan okuyan yardımcı işlevler |
| `pom.xml` | Maven ayar dosyası; projede Java kodu yok, hat bu dosyayı kullanmaz |

## Teknolojiler

Jenkins · Groovy · Docker

Proje Linux üzerinde geliştirildi.
