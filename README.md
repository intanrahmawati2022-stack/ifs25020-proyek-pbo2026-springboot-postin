# PostIn: Generator Caption LinkedIn Mahasiswa Berbasis AI

Proyek Akhir PBO 2026 — Java 25, Spring Boot 4.1.2, Vaadin 25.3.4, JDBC PostgreSQL, Clean Architecture.

Pengguna menulis cerita singkat (proyek, sertifikat, lomba, magang, seminar, refleksi), lalu AI membuat
beberapa versi caption LinkedIn lengkap dengan hashtag, skor kualitas, dan pratinjau "lihat selengkapnya".

## Fitur
- Register, login, logout (sesi bertahan setelah refresh), role ADMIN / USER, password BCrypt (salted).
- Dashboard: kartu ringkasan, tabel cerita dengan cari, filter jenis, urut (default terbaru di atas).
- CRUD cerita (validasi + unggah gambar + modal zoom 1.0x ↔ 1.8x) dan CRUD caption (manual).
- Generate AI: arahan → ProgressBar → pratinjau → pilih → Terapkan (baru tersimpan).
- Profil: nama, password baru (≥ 8 karakter bila diisi), foto.
- Admin: daftar pengguna dan melihat cerita/caption pengguna lain (baca-saja).
- Seed: akun admin dari `ROOT_*` + 5 cerita contoh.

## Rute
| Rute | Akses |
|---|---|
| `/login`, `/register` | Anonim (yang sudah login dialihkan ke `/`) |
| `/`, `/profile` | USER dan ADMIN (belum login → `/login`) |
| `/users`, `/user-posts` | ADMIN (USER biasa → `/`) |
| `/uploads/**`, `/icons/**` | Publik statis (gambar unggahan, ikon) |

## Menjalankan lokal
1. Buat database: `CREATE DATABASE proyek_pbo2026_postin;` (tabel dibuat otomatis oleh `SchemaInitializer`).
2. Salin `.env.example` → `.env`, isi `DB_*`, `ROOT_*`, dan `OPENAI_*`.
3. `./mvnw spring-boot:run` (Windows: `.\mvnw.cmd spring-boot:run`), buka http://localhost:8080
4. Tes + cakupan JaCoCo 100% (hanya `framework/view` dan `framework/auth` yang dikecualikan): `./mvnw clean verify` (produksi/Jenkins: `./mvnw -B clean verify -Pproduction`).

## Arsitektur (Dependency Rule: domain ← usecase ← adapter/framework)
```
src/main/java/org/delcom/ifs25020springbootpostin/
├── App.java  DotEnv.java  config/ (AppConfig = composition root, UploadsWebConfig = /uploads/**)
├── domain/    entity, exception, repository (IRepository<T,ID>), service (port: AI, hasher, storage)
├── usecase/   Auth, Cerita, Caption, GenerateCaption, Dashboard, Seed
├── adapter/   ai (OpenAI HTTP + InMemory), repository (JDBC + InMemory), storage, presenter
└── framework/ auth (AuthSession, AuthGuard, PasswordHasher), view (Vaadin)
```

## Pengaturan AI
`POST {OPENAI_ENDPOINT}/chat/completions` dengan `Authorization: Bearer {OPENAI_KEY}` dan model `OPENAI_MODEL`.
Kalau salah satu kosong, tombol Generate dinonaktifkan dan diberi pesan. Tes tidak pernah memanggil API nyata.

## CI/CD
`Jenkinsfile` (8 stage) + `sonar-project.properties`. Jangan commit `.env`, `OPENAI_KEY`, `DB_PASSWORD`, atau token.

## Deploy di Delcom (urutan)
1. Push ke GitHub (repo `ifs25020-proyek-pbo2026-springboot-postin`, branch `main`). `.env` tidak ikut karena ada di `.gitignore`.
2. Delcom: buat Domain lalu Website (teknologi `java-springboot`, database `none`, sumber `none`).
3. Tab `.env` website: `DB_*`, `ROOT_USERNAME`, `ROOT_NAME`, `ROOT_PASSWORD`, `OPENAI_ENDPOINT`, `OPENAI_KEY`, `OPENAI_MODEL`, `APP_PORT`, `UPLOAD_DIR`.
4. Jenkins: item Pipeline, SCM `Jenkinsfile` (branch `main`, Lightweight checkout), isi "Prepare an environment for the run" dari Detail Website
   (`URL_REDEPLOY`, `URL_PROGRESS`, `DEPLOY_TOKEN`, `WEBSITE_ID`).
5. SonarQube: project key `ifs25020-proyek-pbo2026-springboot-postin`; webhook ke `http://cicd-jenkins:8080/sonarqube-webhook/`.
6. Webhook GitHub: `https://jenkins.delcom.org/github-webhook/`. Push ke `main` memicu pipeline sampai Deploy.
