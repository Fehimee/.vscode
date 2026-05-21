# 🚗 Java Araç Kiralama Sistemi (Car Rental System)

Bu proje, **Nesne Yönelimli Programlama (OOP)** prensipleri ve modern **Yazılım Tasarım Kalıpları (Design Patterns)** kullanılarak geliştirilmiş, Java Swing tabanlı bir masaüstü araç kiralama simülasyonudur.

Sistem; rol bazlı yetkilendirme, dinamik fiyatlandırma stratejileri, birim test (Unit Test) simülasyonları ve NoSQL veritabanı loglama altyapısını tek bir mimaride birleştirir.

## 📌 Proje Hakkında

Uygulama, yazılım mimarisi standartlarına uygun olarak tasarlanmıştır. Güvenlikten ödün vermeden kullanıcı işlemlerini yönetir, `CardLayout` mimarisiyle RAM dostu bir arayüz sunar ve iş kurallarını (business logic) arayüzden tamamen izole eder. 

## 🚀 Temel Özellikler

* **Rol Bazlı Erişim Yönetimi:** Yönetici (Admin) ve Müşteri olmak üzere yetkileri ayrıştırılmış iki farklı kullanıcı modeli.
* **Canlı Sürüş Simülasyonu:** Java Swing Timer kullanılarak anlık kronometre ve saniye bazlı ücret hesaplama işlemleri.
* **Tek Pencere (Single-Window) Tasarımı:** Yeni pencereler açmak yerine `CardLayout` ile tek sayfa üzerinde akıcı ve performanslı ekran geçişleri.
* **Entegre Birim Testleri:** Sistemin matematiksel hesaplamalarını ve nesne üretim mantıklarını denetleyen gömülü test motoru (JUnit yaklaşımı).
* **NoSQL Veri Katmanı:** Sürüş bitiminde verileri JSON formatında loglayan ve gerçek bir bulut veritabanı bağlantısına (Firebase Firestore) hazır altyapı.

## 🏗️ Kullanılan Tasarım Kalıpları (Design Patterns)

Projenin sürdürülebilirliğini (maintainability) artırmak ve kod tekrarını önlemek için 3 temel tasarım kalıbı kullanılmıştır:

1. **Factory Pattern (Yaratımsal):** Kullanıcı nesnelerinin arayüz katmanından bağımsız olarak, özel bir davet koduna (`PROJE2024`) göre "Yönetici" veya "Müşteri" tipinde dinamik olarak üretilmesi için kullanılmıştır.
2. **Proxy Pattern (Yapısal):** Güvenlik duvarı olarak konumlandırılmıştır. Kullanıcıların veritabanı veya ana iş katmanına doğrudan erişmesini engeller; şifre ve yetki kontrolünü arayüz seviyesinde çözümler (Single Responsibility).
3. **Strategy Pattern (Davranışsal):** Fiyatlandırma algoritmalarının karmaşık `if-else` bloklarına dönüşmesini engellemek için kullanılmıştır. "Yolcu" ve "Sürücü" tarifeleri çalışma zamanında (runtime) esnek bir şekilde değiştirilebilir. Gelişime açık, değişime kapalı (Open/Closed) prensibine tam uyumludur.

## 🛠️ Kullanılan Teknolojiler

* **Programlama Dili:** Java (JDK 8 veya üzeri)
* **GUI (Görsel Arayüz):** Java Swing (`JFrame`, `JPanel`, `CardLayout`)
* **Test Mimarisi:** Custom Assertion Engine (JUnit mantığı simülasyonu)
* **Zaman/Tarih Yönetimi:** `java.time.LocalDateTime` ve `Duration` kütüphaneleri

## 🎮 Kurulum ve Çalıştırma

"C:\Users\fehimecardak\Desktop\MASAÜSTÜ\kodlarım\.vscode\Proje5AsamaSistemi.java"
