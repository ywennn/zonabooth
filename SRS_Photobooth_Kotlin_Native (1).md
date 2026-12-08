# Software Requirements Specification (SRS)

## Aplikasi Photobooth Kiosk Android --- Kotlin Native

**Versi dokumen:** 1.0\
**Status:** Draft kebutuhan awal\
**Platform utama:** Android Tablet\
**Teknologi aplikasi:** Kotlin Native\
**Target penggunaan:** Photobooth untuk acara/event dengan operator dan
pengunjung

------------------------------------------------------------------------

## 1. Pendahuluan

### 1.1 Tujuan Dokumen

Dokumen ini menjelaskan kebutuhan perangkat lunak, alur penggunaan,
fitur, arsitektur, integrasi perangkat keras, penyimpanan, sinkronisasi,
serta tahapan pengembangan aplikasi Photobooth Kiosk berbasis Android.

Dokumen menjadi acuan bagi proses desain UI/UX, implementasi, pengujian,
dan pengembangan lanjutan.

### 1.2 Gambaran Produk

Aplikasi berjalan pada tablet Android yang terhubung dengan kamera
eksternal dan printer. Operator mengatur perangkat, template/frame,
layout kanvas, dan pengaturan sesi. Pengunjung menggunakan aplikasi
melalui mode kiosk untuk memilih frame, mengambil foto, meninjau hasil,
mencetak foto, dan mengunduh hasil melalui QR Code.

Aplikasi dirancang dengan prinsip **offline-first**. Fitur inti tetap
dapat digunakan tanpa koneksi internet. Koneksi internet digunakan
terutama untuk sinkronisasi dan penyediaan halaman unduh hasil melalui
web.

### 1.3 Ruang Lingkup

Termasuk dalam ruang lingkup:

-   Aplikasi Android native menggunakan Kotlin.
-   Antarmuka operator dan pengunjung.
-   Integrasi kamera eksternal.
-   Integrasi printer.
-   Pengelolaan frame dan editor kanvas.
-   Pengambilan dan pemrosesan foto.
-   Pembuatan hasil akhir, GIF, dan video jika perangkat mendukung.
-   Pencetakan hasil.
-   Pembuatan QR Code dan halaman unduh berbasis web.
-   Penyimpanan lokal dan sinkronisasi cloud.
-   Pemulihan sesi ketika aplikasi mengalami gangguan.

Di luar ruang lingkup aplikasi Android utama:

-   Sistem operasi atau firmware kamera.
-   Firmware printer.
-   Pengelolaan jaringan lokal di lokasi event.
-   Layanan cloud pihak ketiga di luar konfigurasi aplikasi.
-   Pengembangan driver perangkat keras yang tidak tersedia dari vendor,
    kecuali disepakati sebagai pekerjaan terpisah.

### 1.4 Istilah

  -----------------------------------------------------------------------
  Istilah                             Penjelasan
  ----------------------------------- -----------------------------------
  Operator Mode                       Mode khusus untuk mengatur dan
                                      mengelola aplikasi

  Visitor Mode                        Mode kiosk yang digunakan
                                      pengunjung

  Frame                               Desain bingkai/template hasil foto

  Canvas                              Area kerja dengan ukuran dan
                                      resolusi tertentu

  Slot Foto                           Area pada canvas tempat foto
                                      ditempatkan

  Session                             Satu rangkaian aktivitas pengunjung
                                      dari mulai hingga selesai

  Soft File                           File digital hasil sesi

  QR Token                            Token unik untuk mengakses halaman
                                      unduh

  Offline-first                       Fitur inti tetap berjalan tanpa
                                      koneksi internet

  Outbox Queue                        Antrean pekerjaan yang menunggu
                                      sinkronisasi
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 2. Gambaran Sistem

### 2.1 Komponen Sistem

Sistem terdiri dari:

1.  **Android Photobooth App** --- aplikasi utama yang berjalan pada
    tablet.
2.  **External Camera** --- kamera untuk mengambil foto.
3.  **Printer** --- perangkat untuk mencetak hasil.
4.  **Local Storage** --- penyimpanan foto, hasil render, konfigurasi,
    dan antrean pekerjaan.
5.  **Backend** --- layanan autentikasi operator, metadata sesi, dan
    sinkronisasi.
6.  **Cloud Storage** --- penyimpanan file yang dapat diunduh.
7.  **Web Download Page** --- halaman publik terbatas untuk mengunduh
    hasil menggunakan QR Code.

### 2.2 Aktor Sistem

  -----------------------------------------------------------------------
  Aktor                               Hak akses dan aktivitas
  ----------------------------------- -----------------------------------
  Operator                            Mengatur perangkat, frame, canvas,
                                      sesi, penyimpanan, dan riwayat

  Pengunjung                          Memilih frame, mengambil foto,
                                      melihat hasil, mencetak, dan
                                      mengunduh

  Backend                             Menyimpan metadata dan mengelola
                                      sinkronisasi

  Sistem Android                      Mengelola izin, USB, kamera,
                                      penyimpanan, dan lifecycle aplikasi
  -----------------------------------------------------------------------

### 2.3 Prinsip Desain

-   Aplikasi Android dikembangkan 100% menggunakan Kotlin Native.
-   UI Android menggunakan Jetpack Compose.
-   Arsitektur menggunakan Clean Architecture dan MVVM.
-   Data penting disimpan lokal sebelum proses upload atau cetak.
-   Kegagalan internet tidak boleh menggagalkan sesi foto.
-   Kegagalan printer tidak boleh menghapus hasil foto.
-   Integrasi kamera dan printer dibuat melalui abstraksi agar
    implementasi perangkat dapat diganti.
-   Pengunjung tidak perlu membuat akun.
-   Akses Operator Mode dilindungi PIN atau mekanisme autentikasi lokal.

------------------------------------------------------------------------

## 3. Alur Penggunaan Utama

### 3.1 Alur Operator

1.  Operator membuka aplikasi.
2.  Aplikasi menampilkan halaman Welcome.
3.  Operator menekan dan menahan area logo atau area khusus untuk
    membuka akses operator.
4.  Operator memasukkan PIN.
5.  Aplikasi menampilkan Dashboard Operator.
6.  Operator melakukan pemeriksaan perangkat.
7.  Operator mengatur atau memilih frame aktif.
8.  Operator mengatur sesi dan jumlah cetak.
9.  Operator melakukan tes kamera dan printer.
10. Operator menjalankan pemeriksaan kesiapan.
11. Operator mengaktifkan Visitor Mode.

### 3.2 Alur Pengunjung

1.  Pengunjung melihat halaman Welcome.
2.  Pengunjung memilih frame yang tersedia.
3.  Aplikasi menampilkan persiapan dan preview kamera.
4.  Pengunjung memulai sesi.
5.  Aplikasi menjalankan countdown.
6.  Kamera mengambil foto sesuai jumlah slot atau pengaturan sesi.
7.  Aplikasi menampilkan hasil foto untuk ditinjau.
8.  Pengunjung dapat mengambil ulang foto tertentu atau seluruh foto
    jika diizinkan.
9.  Aplikasi menyusun foto ke dalam frame.
10. Aplikasi menghasilkan file akhir.
11. Pengunjung memilih atau mengikuti pengaturan cetak dan unduh.
12. Aplikasi mencetak hasil jika printer tersedia.
13. Aplikasi menampilkan QR Code untuk mengunduh file digital.
14. Pengunjung menyelesaikan sesi.
15. Aplikasi membersihkan tampilan sesi dan kembali ke Welcome.

### 3.3 Status Sesi

Status sesi yang disarankan:

`INITIALIZED → CAPTURING → REVIEW → RENDERING → READY → COMPLETED`

Status tambahan untuk kondisi gagal atau dibatalkan dapat berupa
`FAILED`, `CANCELLED`, atau `RECOVERY_REQUIRED`.

Status printer dan upload harus disimpan terpisah dari status utama sesi
agar kegagalan salah satu proses tidak mengubah hasil sesi menjadi
gagal.

------------------------------------------------------------------------

## 4. Kebutuhan Fungsional

Prioritas: - **Must:** wajib tersedia untuk versi operasional pertama. -
**Should:** penting, tetapi dapat menyusul setelah fitur inti stabil. -
**Could:** fitur tambahan.

### 4.1 Welcome dan Kiosk

  -----------------------------------------------------------------------
  ID                      Kebutuhan               Prioritas
  ----------------------- ----------------------- -----------------------
  FR-001                  Sistem harus            Must
                          menampilkan halaman     
                          Welcome saat aplikasi   
                          siap digunakan.         

  FR-002                  Sistem harus            Must
                          menyediakan cara khusus 
                          untuk membuka Operator  
                          Mode.                   

  FR-003                  Sistem harus membatasi  Must
                          akses Operator Mode     
                          menggunakan PIN atau    
                          autentikasi operator.   

  FR-004                  Setelah sesi selesai    Must
                          atau timeout, aplikasi  
                          harus kembali ke        
                          Welcome.                

  FR-005                  Aplikasi sebaiknya      Should
                          berjalan dalam mode     
                          kiosk agar pengunjung   
                          tidak mudah keluar dari 
                          aplikasi.               
  -----------------------------------------------------------------------

### 4.2 Dashboard dan Pengaturan Operator

  -----------------------------------------------------------------------
  ID                      Kebutuhan               Prioritas
  ----------------------- ----------------------- -----------------------
  FR-010                  Sistem harus            Must
                          menyediakan Dashboard   
                          Operator.               

  FR-011                  Dashboard harus         Must
                          menampilkan status      
                          kamera, printer,        
                          penyimpanan, dan        
                          koneksi.                

  FR-012                  Operator harus dapat    Must
                          membuka Device          
                          Management.             

  FR-013                  Operator harus dapat    Must
                          membuka Frame           
                          Management.             

  FR-014                  Operator harus dapat    Must
                          membuka Canvas Editor.  

  FR-015                  Operator harus dapat    Must
                          membuka Session         
                          Settings.               

  FR-016                  Operator harus dapat    Should
                          melihat Session         
                          History.                

  FR-017                  Operator harus dapat    Should
                          melihat status cloud    
                          dan antrean             
                          sinkronisasi.           

  FR-018                  Sistem harus            Must
                          menyediakan pemeriksaan 
                          kesiapan sebelum        
                          Visitor Mode            
                          dijalankan.             
  -----------------------------------------------------------------------

### 4.3 Device Management --- Kamera

  -----------------------------------------------------------------------
  ID                      Kebutuhan               Prioritas
  ----------------------- ----------------------- -----------------------
  FR-020                  Sistem harus mendeteksi Must
                          kamera yang didukung    
                          dan menampilkan status  
                          koneksi.                

  FR-021                  Operator harus dapat    Must
                          melihat live preview    
                          kamera.                 

  FR-022                  Operator harus dapat    Should
                          memilih resolusi yang   
                          didukung perangkat.     

  FR-023                  Operator harus dapat    Must
                          melakukan test capture. 

  FR-024                  Sistem harus memberi    Must
                          notifikasi ketika       
                          kamera terputus.        

  FR-025                  Sistem sebaiknya dapat  Could
                          mengatur parameter      
                          kamera yang didukung,   
                          seperti fokus,          
                          exposure, atau flash.   

  FR-026                  Sistem harus menyimpan  Must
                          hasil capture ke        
                          penyimpanan lokal       
                          sebelum proses          
                          lanjutan.               
  -----------------------------------------------------------------------

### 4.4 Device Management --- Printer

  -----------------------------------------------------------------------
  ID                      Kebutuhan               Prioritas
  ----------------------- ----------------------- -----------------------
  FR-030                  Sistem harus            Must
                          menampilkan status      
                          koneksi printer.        

  FR-031                  Operator harus dapat    Must
                          melakukan test print.   

  FR-032                  Operator harus dapat    Should
                          memilih konfigurasi     
                          printer yang tersedia.  

  FR-033                  Sistem harus            Must
                          menampilkan status      
                          pekerjaan cetak.        

  FR-034                  Sistem harus            Must
                          menyediakan mekanisme   
                          retry ketika pencetakan 
                          gagal.                  

  FR-035                  Sistem harus            Must
                          mempertahankan file     
                          hasil meskipun printer  
                          tidak tersedia.         

  FR-036                  Sistem sebaiknya        Should
                          mendukung pengaturan    
                          jumlah salinan.         
  -----------------------------------------------------------------------

### 4.5 Frame Management

  -----------------------------------------------------------------------
  ID                      Kebutuhan               Prioritas
  ----------------------- ----------------------- -----------------------
  FR-040                  Operator harus dapat    Must
                          menambahkan frame dari  
                          file gambar.            

  FR-041                  Sistem harus            Must
                          memvalidasi format file 
                          frame.                  

  FR-042                  Operator harus dapat    Must
                          membuat frame           
                          berdasarkan canvas      
                          baru.                   

  FR-043                  Operator harus dapat    Must
                          mengatur slot foto pada 
                          frame.                  

  FR-044                  Operator harus dapat    Should
                          menambahkan elemen      
                          teks, logo, gambar, dan 
                          QR jika diperlukan.     

  FR-045                  Operator harus dapat    Must
                          melihat preview frame.  

  FR-046                  Operator harus dapat    Must
                          menyimpan,              
                          menggandakan,           
                          mengaktifkan, dan       
                          menonaktifkan frame.    

  FR-047                  Perubahan frame tidak   Must
                          boleh merusak hasil     
                          sesi lama.              

  FR-048                  Sistem harus menyimpan  Must
                          versi atau snapshot     
                          konfigurasi frame yang  
                          digunakan oleh sesi.    
  -----------------------------------------------------------------------

### 4.6 Canvas Editor

Editor harus menggunakan satuan ukuran fisik dan digital.

  -----------------------------------------------------------------------
  ID                      Kebutuhan               Prioritas
  ----------------------- ----------------------- -----------------------
  FR-050                  Operator harus dapat    Must
                          menentukan lebar dan    
                          tinggi canvas.          

  FR-051                  Operator harus dapat    Must
                          memilih satuan mm,      
                          inch, atau pixel.       

  FR-052                  Operator harus dapat    Must
                          menentukan DPI untuk    
                          kebutuhan cetak.        

  FR-053                  Operator harus dapat    Must
                          menentukan orientasi    
                          portrait atau           
                          landscape.              

  FR-054                  Operator harus dapat    Must
                          mengatur background     
                          canvas.                 

  FR-055                  Operator harus dapat    Must
                          menambah, menghapus,    
                          dan mengatur posisi     
                          slot foto.              

  FR-056                  Operator harus dapat    Must
                          mengubah posisi,        
                          ukuran, rotasi, dan     
                          urutan layer elemen.    

  FR-057                  Operator harus dapat    Should
                          menambahkan teks,       
                          gambar, logo, dan       
                          elemen QR.              

  FR-058                  Editor sebaiknya        Should
                          menyediakan snap atau   
                          alignment guide.        

  FR-059                  Editor sebaiknya        Should
                          menyediakan undo dan    
                          redo.                   

  FR-060                  Operator harus dapat    Must
                          menyimpan dan memuat    
                          kembali desain canvas.  
  -----------------------------------------------------------------------

Preset ukuran awal yang disediakan:

-   4R
-   Photo strip 2x6
-   A6
-   A5
-   A4
-   A3
-   A2

Ukuran preset harus dapat diubah atau ditambah melalui konfigurasi.

Setiap slot foto minimal menyimpan:

-   `x`
-   `y`
-   `width`
-   `height`
-   `rotation`
-   `aspectRatio`
-   `order`
-   `layer`

Rasio foto yang disediakan sebagai pilihan awal:

-   3:2
-   4:3
-   1:1
-   4:5
-   Custom

### 4.7 Session Settings

  -----------------------------------------------------------------------
  ID                      Kebutuhan               Prioritas
  ----------------------- ----------------------- -----------------------
  FR-070                  Operator harus dapat    Must
                          mengatur countdown 3,   
                          5, atau 10 detik.       

  FR-071                  Operator harus dapat    Must
                          mengatur jumlah foto    
                          per sesi.               

  FR-072                  Operator harus dapat    Must
                          mengaktifkan atau       
                          menonaktifkan retake.   

  FR-073                  Operator harus dapat    Should
                          mengatur interval       
                          antar-foto.             

  FR-074                  Operator harus dapat    Should
                          mengatur batas waktu    
                          sesi.                   

  FR-075                  Operator harus dapat    Should
                          mengatur idle timeout.  

  FR-076                  Operator harus dapat    Must
                          mengatur jumlah salinan 
                          cetak.                  

  FR-077                  Operator harus dapat    Could
                          mengatur suara          
                          countdown.              

  FR-078                  Operator harus dapat    Should
                          mengatur mirror         
                          preview.                

  FR-079                  Operator harus dapat    Must
                          mengatur format soft    
                          file yang dihasilkan.   

  FR-080                  Operator harus dapat    Should
                          mengatur kebijakan      
                          retensi file lokal.     
  -----------------------------------------------------------------------

### 4.8 Visitor Mode --- Pemilihan Frame dan Capture

  -----------------------------------------------------------------------
  ID                      Kebutuhan               Prioritas
  ----------------------- ----------------------- -----------------------
  FR-090                  Pengunjung harus dapat  Must
                          memilih frame yang      
                          aktif.                  

  FR-091                  Sistem harus            Must
                          menampilkan preview     
                          kamera sebelum sesi     
                          dimulai.                

  FR-092                  Sistem harus            Must
                          menampilkan countdown   
                          sebelum pengambilan     
                          foto.                   

  FR-093                  Sistem harus mengambil  Must
                          foto sesuai jumlah yang 
                          ditentukan.             

  FR-094                  Sistem harus            Must
                          menampilkan progres     
                          jumlah foto yang telah  
                          diambil.                

  FR-095                  Sistem harus menangani  Must
                          kamera terputus saat    
                          sesi berlangsung.       

  FR-096                  Sistem harus menyimpan  Must
                          setiap foto hasil       
                          capture secara lokal.   
  -----------------------------------------------------------------------

### 4.9 Review dan Retake

  -----------------------------------------------------------------------
  ID                      Kebutuhan               Prioritas
  ----------------------- ----------------------- -----------------------
  FR-100                  Sistem harus            Must
                          menampilkan hasil foto  
                          setelah proses capture  
                          selesai.                

  FR-101                  Pengunjung harus dapat  Must
                          melihat hasil foto      
                          sebelum hasil akhir     
                          dibuat.                 

  FR-102                  Pengunjung dapat        Must
                          mengulang foto tertentu 
                          jika fitur retake       
                          aktif.                  

  FR-103                  Pengunjung dapat        Should
                          mengulang seluruh sesi  
                          jika diizinkan oleh     
                          pengaturan.             

  FR-104                  Sistem harus            Must
                          mempertahankan foto     
                          yang tidak diulang.     
  -----------------------------------------------------------------------

### 4.10 Rendering dan Output

  -----------------------------------------------------------------------
  ID                      Kebutuhan               Prioritas
  ----------------------- ----------------------- -----------------------
  FR-110                  Sistem harus menyusun   Must
                          foto ke slot frame yang 
                          sesuai.                 

  FR-111                  Sistem harus            Must
                          menghasilkan file akhir 
                          sesuai dimensi canvas   
                          dan DPI.                

  FR-112                  Sistem harus menyimpan  Must
                          hasil akhir dalam       
                          format JPG.             

  FR-113                  Sistem sebaiknya dapat  Should
                          menghasilkan GIF dari   
                          rangkaian foto.         

  FR-114                  Sistem sebaiknya dapat  Could
                          menghasilkan video MP4  
                          jika perangkat          
                          mendukung.              

  FR-115                  Sistem harus            Must
                          menampilkan status      
                          proses rendering.       

  FR-116                  Kegagalan pembuatan GIF Must
                          atau video tidak boleh  
                          menghapus hasil JPG.    
  -----------------------------------------------------------------------

Jenis output:

1.  **Final JPG** --- hasil foto yang sudah digabung dengan frame.
2.  **Original Photos** --- foto asli hasil kamera.
3.  **GIF** --- animasi dari rangkaian foto, jika diaktifkan.
4.  **Live View MP4** --- video hasil sesi, jika fitur dan perangkat
    mendukung.

### 4.11 Printing

  -----------------------------------------------------------------------
  ID                      Kebutuhan               Prioritas
  ----------------------- ----------------------- -----------------------
  FR-120                  Sistem harus dapat      Must
                          mengirim file hasil     
                          akhir ke printer yang   
                          didukung.               

  FR-121                  Sistem harus            Must
                          menggunakan ukuran      
                          kertas dan konfigurasi  
                          yang sesuai dengan      
                          printer.                

  FR-122                  Sistem harus mencatat   Must
                          status setiap pekerjaan 
                          cetak.                  

  FR-123                  Operator harus dapat    Must
                          mencoba ulang pekerjaan 
                          cetak yang gagal.       

  FR-124                  Sistem harus tetap      Must
                          menyediakan hasil       
                          digital ketika printer  
                          gagal.                  
  -----------------------------------------------------------------------

### 4.12 QR Code dan Web Download

  -----------------------------------------------------------------------
  ID                      Kebutuhan               Prioritas
  ----------------------- ----------------------- -----------------------
  FR-130                  Sistem harus membuat ID Must
                          unik untuk setiap sesi. 

  FR-131                  Sistem harus membuat    Must
                          share token acak yang   
                          tidak mudah ditebak.    

  FR-132                  Sistem harus            Must
                          menghasilkan QR Code    
                          menuju halaman unduh    
                          sesi.                   

  FR-133                  Halaman web harus       Must
                          memvalidasi token       
                          sebelum menampilkan     
                          file.                   

  FR-134                  Pengunjung harus dapat  Must
                          mengunduh file yang     
                          tersedia secara         
                          terpisah.               

  FR-135                  Halaman web harus       Should
                          menampilkan status file 
                          yang masih diproses     
                          atau belum tersedia.    

  FR-136                  Sistem sebaiknya        Should
                          menyediakan masa        
                          berlaku link unduh.     

  FR-137                  Sistem sebaiknya        Could
                          menyediakan mekanisme   
                          permintaan penghapusan  
                          file.                   
  -----------------------------------------------------------------------

Contoh pola URL:

`https://domain-kamu.com/s/{share_token}`

URL tersebut merupakan pola contoh dan harus disesuaikan dengan domain
produksi.

File yang dapat ditampilkan pada halaman unduh:

-   Final JPG
-   Original Photos
-   GIF
-   Live View MP4

Setiap file ditampilkan sebagai pilihan unduh tersendiri. ZIP tidak
diwajibkan.

**Catatan offline:** QR dapat disiapkan secara lokal, tetapi halaman
unduh publik baru dapat digunakan setelah metadata dan file berhasil
diunggah serta token diaktifkan di backend. Saat belum tersinkron,
aplikasi harus menampilkan status menunggu upload dan tidak boleh
memberi kesan bahwa file sudah tersedia online.

### 4.13 Session History

  -----------------------------------------------------------------------
  ID                      Kebutuhan               Prioritas
  ----------------------- ----------------------- -----------------------
  FR-140                  Operator sebaiknya      Should
                          dapat melihat daftar    
                          sesi sebelumnya.        

  FR-141                  Operator sebaiknya      Should
                          dapat melihat waktu,    
                          frame, status cetak,    
                          dan status upload.      

  FR-142                  Operator sebaiknya      Should
                          dapat membuka kembali   
                          hasil sesi lokal.       

  FR-143                  Sistem harus menerapkan Should
                          kebijakan retensi file  
                          sesuai pengaturan.      
  -----------------------------------------------------------------------

### 4.14 Offline dan Sinkronisasi

  -----------------------------------------------------------------------
  ID                      Kebutuhan               Prioritas
  ----------------------- ----------------------- -----------------------
  FR-150                  Sistem harus tetap      Must
                          dapat melakukan capture 
                          tanpa internet.         

  FR-151                  Sistem harus tetap      Must
                          dapat melakukan         
                          rendering tanpa         
                          internet.               

  FR-152                  Sistem harus tetap      Must
                          dapat melakukan         
                          printing tanpa internet 
                          jika koneksi printer    
                          lokal tersedia.         

  FR-153                  Sistem harus menyimpan  Must
                          pekerjaan upload dalam  
                          antrean lokal.          

  FR-154                  Sistem harus mencoba    Must
                          kembali upload ketika   
                          koneksi tersedia.       

  FR-155                  Sistem harus mencegah   Must
                          duplikasi data akibat   
                          retry.                  

  FR-156                  Sistem harus            Should
                          menampilkan jumlah      
                          pekerjaan sinkronisasi  
                          yang tertunda.          

  FR-157                  Sistem harus            Should
                          mengutamakan upload     
                          Final JPG sebelum file  
                          tambahan.               
  -----------------------------------------------------------------------

Prioritas antrean upload yang disarankan:

1.  Final JPG
2.  GIF
3.  Original Photos
4.  Live View MP4

------------------------------------------------------------------------

## 5. Kebutuhan Non-Fungsional

### 5.1 Performa

-   Preview kamera harus terasa responsif pada perangkat target.
-   Perubahan halaman tidak boleh menyebabkan sesi aktif hilang.
-   Rendering harus dilakukan di luar main thread.
-   Proses upload dan pekerjaan tertunda tidak boleh membekukan UI.
-   Aplikasi harus menampilkan indikator progres untuk operasi yang
    memerlukan waktu.

Target numerik performa perlu ditetapkan setelah pengujian pada tablet,
kamera, dan printer yang dipilih.

### 5.2 Keandalan

-   Foto harus disimpan ke lokal sebelum upload atau print.
-   Aplikasi harus dapat memulihkan sesi yang belum selesai setelah
    crash atau restart.
-   Setiap pekerjaan cetak dan upload harus memiliki status.
-   Retry harus aman dan tidak membuat duplikasi.
-   Kegagalan salah satu output tidak boleh menghapus output lain yang
    berhasil.

### 5.3 Keamanan

-   Operator Mode harus dilindungi PIN atau autentikasi.
-   Token unduh harus acak dan tidak mudah ditebak.
-   Bucket penyimpanan cloud sebaiknya private.
-   Akses unduh menggunakan signed URL atau mekanisme akses terbatas.
-   Secret/service-role key backend tidak boleh ditanam di aplikasi
    Android.
-   Data pengunjung tidak boleh ditampilkan ke sesi lain.
-   File sementara dan data sesi harus mengikuti kebijakan retensi.

### 5.4 Kompatibilitas

-   Aplikasi ditargetkan untuk tablet Android yang telah ditentukan.
-   Versi minimum Android harus diputuskan berdasarkan tablet target dan
    kebutuhan library.
-   Dukungan kamera dan printer harus dibuktikan melalui pengujian
    perangkat nyata.
-   Ukuran layar dan orientasi tablet harus diperhitungkan dalam desain
    UI.

### 5.5 Usability

-   Visitor Mode harus sederhana dan dapat digunakan tanpa bantuan
    operator.
-   Tombol utama harus mudah disentuh pada layar tablet.
-   Informasi countdown dan progres foto harus terlihat jelas.
-   Pesan error harus menjelaskan tindakan yang dapat dilakukan pengguna
    atau operator.

------------------------------------------------------------------------

## 6. Integrasi Perangkat Keras

### 6.1 Kamera Eksternal

Dukungan kamera bergantung pada jenis kamera, tablet, Android, dan
protokol koneksi.

Kemungkinan jalur integrasi:

-   **UVC USB Camera:** dapat menggunakan jalur UVC jika perangkat
    Android menyediakan dukungan yang sesuai atau menggunakan
    driver/library tambahan.
-   **PTP USB:** dapat digunakan oleh sebagian kamera DSLR/mirrorless
    untuk kontrol dan transfer foto, bergantung dukungan kamera dan
    implementasi.
-   **Camera Control API / Network API:** digunakan jika kamera
    menyediakan API jaringan yang kompatibel.
-   **HDMI Capture Card:** dapat menyediakan video preview, tetapi tidak
    otomatis menyediakan kontrol shutter atau transfer file kamera.

Aplikasi harus menggunakan abstraksi seperti `CameraController` agar
implementasi tiap jenis kamera tidak mengikat keseluruhan aplikasi.

### 6.2 Printer

Metode integrasi printer dapat berupa:

-   USB melalui SDK atau protokol yang didukung vendor.
-   Wi-Fi atau jaringan lokal.
-   SDK resmi dari produsen printer.
-   Android Print Framework jika sesuai dengan kebutuhan dan alur cetak.

Android Print Framework tidak selalu cocok untuk kebutuhan photobooth
yang membutuhkan pencetakan langsung tanpa dialog sistem. Untuk direct
printing, dukungan vendor atau protokol printer harus diverifikasi.

### 6.3 Validasi Perangkat

Sebelum pengembangan fitur penuh, lakukan Proof of Concept (PoC) untuk
memastikan:

1.  Tablet dapat mendeteksi kamera.
2.  Aplikasi dapat menampilkan live preview.
3.  Aplikasi dapat memicu capture atau menerima foto dari kamera.
4.  Aplikasi dapat menyimpan hasil foto dengan resolusi yang diharapkan.
5.  Tablet dapat terhubung ke printer.
6.  Aplikasi dapat mengirim file uji dan mencetak dengan ukuran yang
    benar.
7.  Perangkat tetap stabil saat digunakan berulang kali.

------------------------------------------------------------------------

## 7. Arsitektur dan Teknologi

### 7.1 Stack yang Direkomendasikan

  -----------------------------------------------------------------------
  Area                                Teknologi
  ----------------------------------- -----------------------------------
  Bahasa Android                      Kotlin

  UI                                  Jetpack Compose

  Arsitektur                          Clean Architecture + MVVM

  Dependency Injection                Hilt

  Database lokal                      Room

  Pengaturan lokal                    DataStore

  Async/background                    Kotlin Coroutines + Flow

  Background jobs                     WorkManager

  Kamera Android                      CameraX/Camera2 jika perangkat
                                      mengekspos kamera melalui Android

  Kamera eksternal                    Driver, SDK, UVC, PTP, atau API
                                      sesuai perangkat

  Pemrosesan gambar                   Android Bitmap/Canvas dan library
                                      pendukung bila diperlukan

  QR Code                             Library QR Code Android

  Backend                             Supabase atau backend setara

  Cloud file storage                  Supabase Storage atau object
                                      storage setara

  Web download                        React/Vite atau teknologi web
                                      setara

  Build Android                       Gradle
  -----------------------------------------------------------------------

Versi dependency harus dipilih dan diuji sebagai satu kombinasi yang
kompatibel ketika proyek dibuat. Jangan menaikkan versi AGP, Kotlin,
Compose, dan library secara terpisah tanpa pengujian build.

### 7.2 Lapisan Arsitektur

**Presentation** - Compose Screen - ViewModel - UI State - Navigation

**Domain** - Entity/model domain - Repository interface - Use case -
Business rules

**Data** - Repository implementation - Room DAO dan entity - Remote data
source - API client - File storage - Sync queue

**Hardware** - Camera driver - Printer driver - USB/device connection
manager

**Processing** - Image compositor - Canvas renderer - JPG exporter - GIF
generator - Video generator - QR generator

### 7.3 Struktur Folder Awal

``` text
app/
└── src/main/java/com/example/photobooth/
    ├── MainActivity.kt
    ├── core/
    │   ├── common/
    │   ├── designsystem/
    │   ├── navigation/
    │   ├── permission/
    │   ├── network/
    │   └── util/
    ├── feature/
    │   ├── welcome/
    │   ├── operator/
    │   ├── dashboard/
    │   ├── device/
    │   ├── camera/
    │   ├── printer/
    │   ├── frame/
    │   ├── canvas/
    │   ├── session/
    │   ├── review/
    │   ├── result/
    │   ├── history/
    │   └── settings/
    ├── domain/
    │   ├── model/
    │   ├── repository/
    │   └── usecase/
    ├── data/
    │   ├── local/
    │   ├── remote/
    │   ├── repository/
    │   └── sync/
    ├── hardware/
    │   ├── camera/
    │   └── printer/
    └── processing/
        ├── image/
        ├── canvas/
        ├── gif/
        ├── video/
        └── qr/
```

Struktur ini merupakan titik awal dan dapat disesuaikan menjadi
multi-module Gradle ketika ukuran proyek bertambah.

------------------------------------------------------------------------

## 8. Rancangan Data

### 8.1 Entitas Lokal

Entitas inti yang disarankan:

  Entitas        Fungsi
  -------------- --------------------------------------
  AppSettings    Pengaturan umum aplikasi
  DeviceConfig   Konfigurasi kamera dan printer
  Frame          Metadata frame
  FrameSlot      Posisi dan ukuran slot foto
  FrameElement   Elemen teks, gambar, logo, atau QR
  Session        Data utama sesi
  SessionPhoto   Foto asli hasil capture
  SessionAsset   File hasil render dan file pendukung
  PrintJob       Antrean dan status cetak
  SyncJob        Antrean upload/sinkronisasi

### 8.2 Entitas Backend

Tabel backend yang dapat digunakan:

-   `booths`
-   `booth_settings`
-   `devices`
-   `frames`
-   `frame_slots`
-   `frame_elements`
-   `sessions`
-   `session_assets`
-   `print_jobs`
-   `sync_logs`

Nama dan relasi tabel final perlu disesuaikan dengan kebutuhan
multi-booth, jumlah operator, dan kebijakan penyimpanan.

### 8.3 Contoh Data Sesi

``` text
Session
- id
- booth_id
- frame_id
- frame_version
- started_at
- completed_at
- status
- share_token
- upload_status
- created_at
```

``` text
SessionAsset
- id
- session_id
- asset_type
- local_path
- remote_path
- mime_type
- file_size
- status
- created_at
```

File harus memiliki identitas stabil agar proses retry upload tidak
membuat file ganda.

------------------------------------------------------------------------

## 9. Penyimpanan dan Manajemen File

### 9.1 Penyimpanan Lokal

Struktur direktori konseptual:

``` text
photobooth/
├── frames/
├── sessions/
│   └── {session_id}/
│       ├── originals/
│       ├── rendered/
│       ├── gif/
│       ├── video/
│       └── metadata/
├── temp/
└── logs/
```

Implementasi fisik harus mengikuti aturan scoped storage Android. File
yang perlu dibagikan ke aplikasi lain atau galeri harus diekspor melalui
mekanisme Android yang sesuai.

### 9.2 Kebijakan File

-   Simpan foto asli setelah capture.
-   Simpan hasil akhir setelah rendering.
-   Jangan menghapus file sebelum status penyimpanan dan kebutuhan
    retensi terpenuhi.
-   File sementara dapat dibersihkan setelah proses terkait selesai.
-   Operator perlu mengetahui penggunaan ruang penyimpanan.
-   Sediakan penanganan ketika ruang penyimpanan hampir habis.

------------------------------------------------------------------------

## 10. Sinkronisasi dan Penanganan Offline

### 10.1 Prinsip Sinkronisasi

Database lokal menjadi sumber operasional utama selama event. Backend
menerima metadata dan file setelah koneksi tersedia.

Alur umum:

1.  Sesi dibuat di database lokal.
2.  Foto disimpan ke penyimpanan lokal.
3.  Hasil akhir dirender dan disimpan.
4.  Print job dibuat jika perlu.
5.  Sync job dibuat untuk setiap file yang perlu diunggah.
6.  WorkManager memproses antrean saat kondisi jaringan memungkinkan.
7.  Status lokal diperbarui setelah server mengonfirmasi proses.

### 10.2 Idempotensi

Setiap operasi sinkronisasi harus memiliki ID unik atau idempotency key.
Jika jaringan terputus setelah server menerima file tetapi sebelum
aplikasi menerima respons, retry tidak boleh membuat duplikasi.

### 10.3 Kondisi Gangguan

  -----------------------------------------------------------------------
  Kondisi                             Perilaku yang diharapkan
  ----------------------------------- -----------------------------------
  Internet terputus                   Sesi tetap berjalan dan file
                                      disimpan lokal

  Kamera terputus                     Capture dihentikan sementara dan
                                      operator diberi notifikasi

  Printer offline                     Hasil tetap disimpan; print job
                                      menunggu atau dapat dicoba ulang

  Upload gagal                        Job tetap berada dalam antrean

  Aplikasi crash                      Sesi yang belum selesai dapat
                                      dipulihkan

  Tablet restart                      Status sesi dan antrean dibaca
                                      kembali dari database

  Penyimpanan hampir penuh            Aplikasi memberi peringatan dan
                                      mencegah proses yang berisiko
                                      kehilangan file

  GIF gagal dibuat                    JPG final tetap tersedia

  Video gagal dibuat                  Output lain tetap tersedia

  QR belum tersinkron                 Tampilkan status menunggu upload
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 11. Keamanan dan Privasi

-   Setiap sesi memiliki identitas unik.
-   Share token harus dibuat secara acak dan tidak menggunakan nomor
    urut sesi sebagai token.
-   File cloud tidak boleh terbuka secara publik tanpa mekanisme akses.
-   URL unduh dapat menggunakan signed URL dengan masa berlaku.
-   Operator dapat mengatur retensi file.
-   Aplikasi harus memisahkan data antar-sesi.
-   Log tidak boleh menyimpan token rahasia atau kredensial.
-   Kunci administratif backend tidak boleh disimpan di APK.

Kebijakan privasi, persetujuan pengunjung, masa penyimpanan, dan
prosedur penghapusan data perlu ditetapkan sebelum aplikasi digunakan
secara komersial.

------------------------------------------------------------------------

## 12. Pengujian dan Kriteria Penerimaan

### 12.1 Pengujian Fungsional

-   Operator dapat masuk dan keluar dari Operator Mode.
-   Operator dapat menghubungkan dan menguji kamera.
-   Operator dapat menguji printer.
-   Operator dapat membuat dan mengaktifkan frame.
-   Operator dapat membuat canvas dan mengatur slot foto.
-   Pengunjung dapat menjalankan sesi hingga selesai.
-   Pengunjung dapat melakukan retake sesuai pengaturan.
-   Sistem dapat membuat JPG final.
-   Sistem dapat mencetak hasil pada printer yang didukung.
-   Sistem dapat menghasilkan QR dan halaman unduh setelah sinkronisasi
    berhasil.

### 12.2 Pengujian Offline

-   Jalankan satu sesi penuh tanpa internet.
-   Pastikan semua foto dan hasil akhir tersimpan lokal.
-   Pastikan print lokal tetap berfungsi jika printer tersedia.
-   Pulihkan koneksi dan pastikan antrean upload diproses.
-   Uji retry berulang dan pastikan tidak ada duplikasi.

### 12.3 Pengujian Ketahanan

-   Cabut koneksi kamera saat preview.
-   Cabut kamera saat sesi.
-   Matikan printer saat proses cetak.
-   Tutup paksa aplikasi ketika sesi berlangsung.
-   Restart tablet ketika ada antrean upload.
-   Uji kondisi ruang penyimpanan rendah.
-   Uji beberapa sesi berturut-turut.

### 12.4 Kriteria Go-Live

Aplikasi belum boleh dinyatakan siap produksi sebelum:

1.  Kamera target lolos uji preview, capture, dan transfer.
2.  Printer target lolos uji cetak berulang.
3.  Ukuran dan kualitas hasil cetak sesuai kebutuhan.
4.  Sesi dapat berjalan tanpa internet.
5.  Pemulihan sesi dan antrean telah diuji.
6.  QR hanya aktif ketika file benar-benar tersedia.
7.  Operator dapat mengetahui status perangkat dan pekerjaan tertunda.

------------------------------------------------------------------------

## 13. Roadmap Pengembangan

### Tahap 1 --- Hardware Proof of Concept

-   Tentukan tablet Android.
-   Tentukan kamera eksternal.
-   Tentukan printer.
-   Uji koneksi, preview, capture, transfer, dan cetak.
-   Putuskan jalur integrasi final berdasarkan hasil pengujian.

**Output:** bukti bahwa kombinasi perangkat keras dapat digunakan.

### Tahap 2 --- Fondasi Android

-   Buat proyek Kotlin Native.
-   Setup Compose dan navigation.
-   Setup dependency injection.
-   Setup Room dan DataStore.
-   Setup logging dan error handling.
-   Buat Welcome dan Operator Mode dasar.

**Output:** aplikasi dasar yang dapat dijalankan pada tablet.

### Tahap 3 --- Operator Mode

-   Dashboard.
-   Device Management.
-   Session Settings.
-   Frame Management dasar.
-   Pemeriksaan kesiapan perangkat.

**Output:** operator dapat mengonfigurasi aplikasi.

### Tahap 4 --- Canvas dan Frame Engine

-   Canvas Editor.
-   Slot foto.
-   Layer dan transform.
-   Preset ukuran.
-   Preview.
-   Penyimpanan versi frame.

**Output:** frame dapat dibuat dan digunakan untuk rendering.

### Tahap 5 --- Visitor Mode

-   Pemilihan frame.
-   Preview kamera.
-   Countdown.
-   Capture.
-   Review.
-   Retake.
-   Alur reset sesi.

**Output:** alur photobooth lokal berjalan end-to-end.

### Tahap 6 --- Image Processing

-   Compositing foto dan frame.
-   Export JPG.
-   GIF.
-   Video jika diperlukan.
-   Validasi ukuran dan kualitas output.

**Output:** seluruh output digital yang diprioritaskan tersedia.

### Tahap 7 --- Printer Engine

-   Integrasi SDK/protokol printer.
-   Test print.
-   Print queue.
-   Retry.
-   Pengaturan ukuran dan salinan.

**Output:** pencetakan dapat dilakukan secara stabil.

### Tahap 8 --- Backend dan QR Download

-   Integrasi backend.
-   Upload file.
-   Share token.
-   QR Code.
-   Web download page.
-   Signed URL dan masa berlaku.

**Output:** pengunjung dapat mengunduh file melalui QR setelah
sinkronisasi.

### Tahap 9 --- Reliability dan Kiosk

-   Offline queue.
-   Recovery.
-   Kiosk mode.
-   Retensi file.
-   Stress test.
-   Uji event simulasi.

**Output:** aplikasi siap diuji dalam kondisi operasional.

------------------------------------------------------------------------

## 14. Risiko dan Keputusan yang Belum Final

  -----------------------------------------------------------------------
  Area                                Risiko / keputusan
  ----------------------------------- -----------------------------------
  Tablet                              Model tablet dan versi Android
                                      belum ditentukan

  Kamera                              Merek, model, protokol, dan cara
                                      koneksi belum ditentukan

  Printer                             Merek, model, ukuran kertas, dan
                                      SDK belum ditentukan

  UVC                                 Dukungan UVC bergantung pada
                                      Android dan perangkat target

  PTP                                 Dukungan kontrol kamera berbeda
                                      untuk setiap model kamera

  Printing                            Tidak semua printer mendukung
                                      direct printing dari Android

  Video                               Pembuatan MP4 dapat meningkatkan
                                      beban CPU, memori, dan penyimpanan

  Cloud                               Provider, biaya, region, dan
                                      kebijakan retensi perlu ditetapkan

  Web                                 Domain dan desain halaman download
                                      belum ditetapkan

  Kiosk                               Metode lock task/device owner
                                      bergantung pada konfigurasi
                                      perangkat
  -----------------------------------------------------------------------

Keputusan perangkat keras harus dibuat sebelum implementasi final modul
kamera dan printer.

------------------------------------------------------------------------

## 15. Rekomendasi Urutan Implementasi

Urutan paling aman adalah membuktikan kompatibilitas perangkat keras
terlebih dahulu, kemudian membangun alur aplikasi lokal sampai selesai,
baru menambahkan cloud dan QR.

Prioritas MVP:

1.  Kotlin Native + Compose.
2.  Operator Mode dan pengaturan dasar.
3.  Koneksi kamera dan capture.
4.  Frame sederhana dan rendering JPG.
5.  Review dan retake.
6.  Printing.
7.  Penyimpanan lokal dan pemulihan sesi.
8.  QR, backend, dan web download.
9.  GIF/video serta fitur tambahan.

**Prinsip utama:** hasil foto harus aman tersimpan secara lokal sebelum
aplikasi mencoba mencetak atau mengunggahnya. Kegagalan internet,
printer, GIF, atau video tidak boleh menghilangkan hasil utama berupa
JPG.

------------------------------------------------------------------------

## 16. Catatan Finalisasi

Dokumen ini merupakan SRS draft berdasarkan kebutuhan dan alur yang
telah dibahas. Sebelum menjadi spesifikasi implementasi final, lengkapi
keputusan berikut:

-   Model tablet Android.
-   Merek dan model kamera eksternal.
-   Metode koneksi kamera.
-   Merek dan model printer.
-   Ukuran kertas dan kebutuhan kualitas cetak.
-   Apakah GIF dan MP4 wajib untuk MVP atau fitur lanjutan.
-   Provider backend dan domain halaman unduh.
-   Kebijakan masa berlaku dan penghapusan file.
-   Apakah aplikasi digunakan pada satu booth atau banyak booth.

Setelah informasi tersebut ditetapkan, spesifikasi integrasi perangkat,
batas performa, versi Android minimum, dan dependency Gradle dapat
dikunci.
