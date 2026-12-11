
// Backend'de cihaz bilgilerini döndüren API adresini tanımlıyoruz.
// API adresini tek bir yerde tutarak gerektiğinde kolayca değiştirebiliriz.
const API_URL = "/api/devices";


// HTML içerisindeki cihaz kartlarının ekleneceği alanı buluyoruz.
// index.html dosyasında id="device-container" olan div'i seçer.
const deviceContainer = document.getElementById("device-container");


// Backend'den cihaz verilerini almak için asenkron bir fonksiyon oluşturuyoruz.
async function fetchDevices() {

    try {
        // API'ye GET isteği gönderiyoruz.
        // await, backend'den yanıt gelene kadar bu fonksiyonun ilgili satırda beklemesini sağlar.
        const response = await fetch(API_URL);


        // HTTP yanıtının başarılı olup olmadığını kontrol ediyoruz.
        // Örneğin 404 veya 500 gibi bir yanıt geldiyse hata oluşturuyoruz.
        if (!response.ok) {
            throw new Error("Cihaz verileri alınamadı.");
        }


        // Backend'den gelen JSON verisini JavaScript nesnesine dönüştürüyoruz.
        const devices = await response.json();


        // Gelen cihaz verilerini kullanarak HTML üzerinde kartları oluşturuyoruz.
        renderDevices(devices);

        // Cihazların toplam ve durum sayılarını güncelliyoruz.
        updateSummary(devices);


    } catch (error) {

        // İstek sırasında hata oluşursa hata mesajını tarayıcı konsoluna yazdırıyoruz.
        console.error("API hatası:", error);
    }
}

// Cihaz kartlarını dinamik olarak oluşturacak fonksiyon.
function renderDevices(devices) {

    // Önceki kartları temizliyoruz.
    // Böylece her yenilemede aynı cihaz kartları tekrar tekrar eklenmez.
    deviceContainer.innerHTML = "";


    // Backend'den gelen cihaz listesindeki her cihaz için işlem yapıyoruz.
    devices.forEach(device => {

        // Yeni bir HTML div elementi oluşturuyoruz.
        const card = document.createElement("div");


        // Kartın CSS sınıfını cihazın durumuna göre belirliyoruz.
        // Örneğin UP -> device-card up
        // DOWN -> device-card down
        card.className = `device-card ${device.status.toLowerCase()}`;


        // Cihazın kontrol sonuçlarını HTML formatına dönüştürüyoruz.
        // map() her kontrol sonucunu bir HTML satırına dönüştürür.
        // join("") oluşturulan satırları tek bir metinde birleştirir.
        const checksHtml = device.checks.map(check => `
            <div class="check-result">

                <span>${check.type}</span>

                <span>${check.ok ? "Başarılı" : "Başarısız"}</span>

                <span>${check.responseTimeMs} ms</span>

            </div>
        `).join("");


        // Cihazın bilgilerini kartın HTML içeriğine yerleştiriyoruz.
        card.innerHTML = `
            <h3>${device.name}</h3>

            <p>Grup: ${device.group}</p>

            <p>IP / Host: ${device.host}</p>


            <span class="status ${device.status.toLowerCase()}">
                ${device.status}
            </span>


            <div class="checks">
                ${checksHtml}
            </div>


            <p class="last-checked">
                Son kontrol: ${device.lastChecked ?? "-"}
            </p>
        `;


        // Oluşturduğumuz cihaz kartını HTML'deki cihaz alanına ekliyoruz.
        deviceContainer.appendChild(card);

    });
}



// Dashboard üzerindeki özet sayılarını güncelleyen fonksiyon.
function updateSummary(devices) {

    // Toplam cihaz sayısını buluyoruz.
    // devices.length, listedeki toplam eleman sayısını verir.
    document.getElementById("total-devices").textContent =
        devices.length;


    // Durumu UP olan cihazları filtreleyip sayılarını buluyoruz.
    document.getElementById("up-count").textContent =
        devices.filter(device => device.status === "UP").length;


    // Durumu DEGRADED olan cihazların sayısını buluyoruz.
    document.getElementById("degraded-count").textContent =
        devices.filter(device => device.status === "DEGRADED").length;


    // Durumu DOWN olan cihazların sayısını buluyoruz.
    document.getElementById("down-count").textContent =
        devices.filter(device => device.status === "DOWN").length;


    // Son güncelleme saatini gösteriyoruz.
    document.getElementById("last-update").textContent =
        new Date().toLocaleTimeString("tr-TR");
}



// Sayfa ilk açıldığında backend'den cihaz verilerini alıyoruz.
fetchDevices();


// fetchDevices fonksiyonunu her 10 saniyede bir tekrar çalıştırıyoruz.
// 10000 milisaniye = 10 saniye.
setInterval(fetchDevices, 10000);
