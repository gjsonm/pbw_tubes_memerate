# pbw_tubes
## Getting Started

## Panduan  

1. Pull dari Branch 'dev'

Pastikan Anda telah berada pada direktori project, lalu ambil kode terbaru dari branch ```dev```:
```bash
git checkout dev
git pull origin dev
```
2. Pastikan Versi Java Sesuai dengan build.gradle

Sesuaikan konfigurasi Java pada file build.gradle agar kompatibel dengan versi Java yang terpasang di komputer Anda.

Contoh konfigurasi yang dapat disesuaikan:
``` bash
java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)
	}
}
```

3. Ubah Password Database pada application.properties

Atur kredensial database di:

src/main/resources/application.properties
``` bash
spring.application.name=pbw_tubes

spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD
spring.datasource.url=jdbc:postgresql://localhost:5432/NAMA_DATABASE

spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.manimum-idle=5
spring.datasource.hikari.idle-timeout=30000
```
Sesuaikan password dan nama database dengan konfigurasi lokal Anda.

4. Eksekusi DDL dan DML untuk Inisialisasi

Untuk setup awal, jalankan file berikut:

database/ddl.sql
database/dml.sql


Eksekusi kedua file tersebut pada PostgreSQL untuk membuat struktur tabel serta mengisi data awal sebelum menjalankan aplikasi.

Menjalankan Aplikasi

Setelah konfigurasi selesai, jalankan aplikasi dengan perintah:
```bash 
./gradlew bootRun
```