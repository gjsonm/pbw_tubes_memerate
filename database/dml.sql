--dml tolong di run per baris tabel misal categories dulu, lalu baru user, dst
INSERT INTO categories (name) VALUES
('Musik'),
('Politik'),
('Absurd'),
('Relatable'),
('Sticker'),
('Bapak2'),
('Dark Humor'),
('Prank'),
('Random'),
('Makanan');
-- sebelum menjalankan update user ini tolong buat dulu 5 user dengan password 'admin123' dan semua filed diisi bebas 
UPDATE users
SET
  username = 'azuranst',
  email = 'azuranst@gmail.com',
  role = 'MEMBER',
  full_name = 'AZARIEL RANS ENTERTAINMENT',
  profile_pic = '/uploads/profiles/800ccba4-912f-4e40-aade-d1c796814341.webp',
  created_at = '2025-12-14 21:02:52.928062',
  is_active = TRUE
WHERE id = 5;

UPDATE users
SET
  username = 'madianha',
  email = 'madianha@gmail.com',
  role = 'MEMBER',
  full_name = 'MADAME HANDOEK',
  profile_pic = '/uploads/profiles/e549686f-e92f-4900-a1cd-0d97803517dc.jpg',
  created_at = '2025-12-14 20:54:00.559774',
  is_active = TRUE
WHERE id = 4;

UPDATE users
SET
  username = 'iconn',
  email = 'icon@gmail.com',
  role = 'MEMBER',
  full_name = 'ICONNN TOOOOLLL',
  profile_pic = '/assets/PP.jpg',
  created_at = '2025-12-14 20:34:02.325631',
  is_active = TRUE
WHERE id = 2;

UPDATE users
SET
  username = 'blinkz',
  email = 'blinkz@gmail.com',
  role = 'MODERATOR',
  full_name = 'The BlinkzTzy',
  profile_pic = '/uploads/profiles/85541858-dead-4088-afd8-06088189737e.jpg',
  created_at = '2025-12-14 20:14:04.670601',
  is_active = TRUE
WHERE id = 1;

UPDATE users
SET
  username = 'lost',
  email = 'lost@gmail.com',
  role = 'MEMBER',
  full_name = 'Lost Sky',
  profile_pic = '/uploads/profiles/fad1892b-e927-4822-b570-9e964e5045e5.jpg',
  created_at = '2025-12-14 20:44:18.764551',
  is_active = TRUE
WHERE id = 3;



-- Hapus data lama (opsional, agar tidak duplicate key error)
-- DELETE FROM memes; 

INSERT INTO memes (
    id, user_id, category_id, title, caption, file_path, file_url, 
    media_type, content_type, file_size, upvote_count, comment_count, 
    is_locked, is_active, created_at
) VALUES 
(10, 2, 6, 'Nah kannn', 'azab kek inget umur', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\fff38f13-f4f5-4275-8197-b98b4d3186aa_bapack4.mp4', '/uploads/memes/fff38f13-f4f5-4275-8197-b98b4d3186aa_bapack4.mp4', 'VIDEO', 'video/mp4', 1764459, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 20:36:49.859846'),

(11, 2, 9, 'Lah Ko bisa', 'Lagi serius padahal', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\25d92f01-4802-433b-bc8e-89938860ebcc_agama1.mp4', '/uploads/memes/25d92f01-4802-433b-bc8e-89938860ebcc_agama1.mp4', 'VIDEO', 'video/mp4', 1035614, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 20:37:52.615643'),

(12, 2, 3, 'WOAH SEDAPNYA', 'ALAMAKK', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\205f3857-a144-405e-8ab0-05476d265513_otomotif1.mp4', '/uploads/memes/205f3857-a144-405e-8ab0-05476d265513_otomotif1.mp4', 'VIDEO', 'video/mp4', 3145095, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 20:38:32.649515'),

(8, 2, 9, 'Dikala Anda Menonton Televisi', 'kasian ga di waro', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\2873b960-d18d-4867-bb0e-983371d411ab_absurd2.mp4', '/uploads/memes/2873b960-d18d-4867-bb0e-983371d411ab_absurd2.mp4', 'VIDEO', 'video/mp4', 339863, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 20:35:23.777385'),

(13, 2, 8, 'Aduh Ga Sengaja Jier', '', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\661a2ac4-bbd1-40cd-8345-e8911db9131e_prank1.mp4', '/uploads/memes/661a2ac4-bbd1-40cd-8345-e8911db9131e_prank1.mp4', 'VIDEO', 'video/mp4', 780994, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 20:40:40.809561'),

(17, 3, 10, 'Perasaan ga gitu deh lagunya', 'Kok ganti lagu kwakwkwak', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\c755b5b2-96a4-499b-9e51-2ed40485799f_musik1.mp4', '/uploads/memes/c755b5b2-96a4-499b-9e51-2ed40485799f_musik1.mp4', 'VIDEO', 'video/mp4', 9675126, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 20:46:17.125903'),

(1, 1, 9, 'Hah gimana ?!', 'Fokus mba', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\fa33142f-19c4-44dd-aec7-f4f365bd6f71_absurd.mp4', '/uploads/memes/fa33142f-19c4-44dd-aec7-f4f365bd6f71_absurd.mp4', 'VIDEO', 'video/mp4', 237088, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 20:15:23.387397'),

(16, 2, 9, 'Ilang kemana dah', 'awokawoao', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\e39f796e-abd0-4160-93e7-458bc8b9ad01_random5.mp4', '/uploads/memes/e39f796e-abd0-4160-93e5-458bc8b9ad01_random5.mp4', 'VIDEO', 'video/mp4', 726299, floor(random() * (3000-5+1) + 5)::int, 1, (random() > 0.8), true, '2025-12-14 20:43:08.084201'),

(15, 2, 5, 'Pura pura ga liat', 'sticker baru nichh', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\55f69755-191b-442d-b1b8-e0f0036d9ed8_stickerwa.jpg', '/uploads/memes/55f69755-191b-442d-b1b8-e0f0036d9ed8_stickerwa.jpg', 'IMAGE', 'image/jpeg', 34885, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 20:42:34.28314'),

(9, 2, 7, 'Jawabannya apa gaes', 'diluar nurul', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\60c92bb1-dbe6-43c8-be55-40331af075a0_darkjokes2.mp4', '/uploads/memes/60c92bb1-dbe6-43c8-be55-40331af075a0_darkjokes2.mp4', 'VIDEO', 'video/mp4', 2494550, floor(random() * (3000-5+1) + 5)::int, 1, (random() > 0.8), true, '2025-12-14 20:36:13.645716'),

(6, 1, 4, 'Besok Aja lah', 'Relate ga sih temen temen', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\cdc374b3-8de5-47fd-a147-8806f7f2152b_relateable1.mp4', '/uploads/memes/cdc374b3-8de5-47fd-a147-8806f7f2152b_relateable1.mp4', 'VIDEO', 'video/mp4', 461090, floor(random() * (3000-5+1) + 5)::int, 1, (random() > 0.8), true, '2025-12-14 20:32:44.010781'),

(7, 1, 2, 'WOAH KAGET', 'IH TAKOETNYA', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\6e265eab-e285-4452-b070-a335a1929326_politik1.mp4', '/uploads/memes/6e265eab-e285-4452-b070-a335a1929326_politik1.mp4', 'VIDEO', 'video/mp4', 1824232, floor(random() * (3000-5+1) + 5)::int, 1, (random() > 0.8), true, '2025-12-14 20:33:30.946161'),

(20, 3, 2, 'M untuk Mulyono, W untuk Widodo', 'Ayolah Patrick', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\bf202a1b-e13b-4fa9-b383-9542239da704_politik3.mp4', '/uploads/memes/bf202a1b-e13b-4fa9-b383-9542239da704_politik3.mp4', 'VIDEO', 'video/mp4', 3541175, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 20:51:05.498848'),

(21, 3, 6, 'Tips n Trick', 'gitu gaes ternyata caranya', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\69c77587-4bcc-404c-8e69-d40b14ccbbc5_bapack5.mp4', '/uploads/memes/69c77587-4bcc-404c-8e69-d40b14ccbbc5_bapack5.mp4', 'VIDEO', 'video/mp4', 762048, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 20:51:58.719336'),

(22, 3, 9, 'Cukur di Salon Adriana', 'Cukur bulu bulu you', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\12c4060d-3727-4263-9ea3-3cb35e806b0a_random2.mp4', '/uploads/memes/12c4060d-3727-4263-9ea3-3cb35e806b0a_random2.mp4', 'VIDEO', 'video/mp4', 7977010, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 20:52:48.538069'),

(3, 1, 3, 'Ini manusia tembus pandang', '', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\712d33bc-4fa3-4f14-b815-7a63ee1036e0_tengoklatuha.mp4', '/uploads/memes/712d33bc-4fa3-4f14-b815-7a63ee1036e0_tengoklatuha.mp4', 'VIDEO', 'video/mp4', 1134757, floor(random() * (3000-5+1) + 5)::int, 2, (random() > 0.8), true, '2025-12-14 20:17:37.871793'),

(19, 3, 3, 'tactic', 'strategy', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\fecac17d-e0f5-494b-bd31-684a613df0db_random7.mp4', '/uploads/memes/fecac17d-e0f5-494b-bd31-684a613df0db_random7.mp4', 'VIDEO', 'video/mp4', 1597994, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 20:50:17.460123'),

(4, 1, 2, 'Kok kek kenal', 'mirip siapa ya', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\e4d541c9-4a93-484c-8334-95eb1c71bbad_politik5.gif', '/uploads/memes/e4d541c9-4a93-484c-8334-95eb1c71bbad_politik5.gif', 'GIF', 'image/gif', 638223, floor(random() * (3000-5+1) + 5)::int, 1, (random() > 0.8), true, '2025-12-14 20:18:16.608928'),

(2, 1, 3, 'HAHAHAHAHA', 'kagetan', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\85402bdd-8768-4df2-af9a-1269544d673f_random4.mp4', '/uploads/memes/85402bdd-8768-4df2-af9a-1269544d673f_random4.mp4', 'VIDEO', 'video/mp4', 585435, floor(random() * (3000-5+1) + 5)::int, 1, (random() > 0.8), true, '2025-12-14 20:16:20.398442'),

(23, 4, 6, 'Salah mulu', 'jokes bapack-bapack', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\53f229ee-a450-4881-a268-70b4839fcee6_bapack3.mp4', '/uploads/memes/53f229ee-a450-4881-a268-70b4839fcee6_bapack3.mp4', 'VIDEO', 'video/mp4', 597074, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 20:56:09.763902'),

(5, 1, 7, 'Orang kenyang di Afrika disebut ?', 'Tebak jawabannya di kolom komentar', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\7e20a57a-23a9-4cd2-b844-f1d9e318d2aa_darkJokes.mp4', '/uploads/memes/7e20a57a-23a9-4cd2-b844-f1d9e318d2aa_darkJokes.mp4', 'VIDEO', 'video/mp4', 890843, floor(random() * (3000-5+1) + 5)::int, 1, (random() > 0.8), true, '2025-12-14 20:31:33.43445'),

(14, 2, 9, 'Apa yang kurang', 'Kek ada yg kurang ga sih', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\94ba228d-4b0c-4a76-95f2-4dfe420455a0_random1.mp4', '/uploads/memes/94ba228d-4b0c-4a76-95f2-4dfe420455a0_random1.mp4', 'VIDEO', 'video/mp4', 2598993, floor(random() * (3000-5+1) + 5)::int, 2, (random() > 0.8), true, '2025-12-14 20:41:19.640252'),

(18, 3, 10, 'Ge En eR euy', 'GnR pas lagi ngekos di cikudapateuh', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\2d05c745-a19e-452e-87a6-e64f58162fbd_musik2.mp4', '/uploads/memes/2d05c745-a19e-452e-87a6-e64f58162fbd_musik2.mp4', 'VIDEO', 'video/mp4', 9841404, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 20:47:53.652408'),

(24, 1, 4, 'PEMBOHONG KAU PEMBOHONG', 'Katanya sih mau bantuin backend buat pbw aslinya mah front end kelar aja udah syukur WOAKAOWKOAWKOAW', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\486ec5c8-f113-4616-8fd6-40863ef52fa8_Patrick_ Pembohong Kau Pembohong.mp4', '/uploads/memes/486ec5c8-f113-4616-8fd6-40863ef52fa8_Patrick_ Pembohong Kau Pembohong.mp4', 'VIDEO', 'video/mp4', 400007, 9923, 9, (random() > 0.8), true, '2025-12-14 20:57:57.533772'),

(25, 4, 8, 'Harmless prank', 'lucu bgt harmless prank', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\87087d1a-3f85-43fc-ad85-9effe64c68f9_prank2.mp4', '/uploads/memes/87087d1a-3f85-43fc-ad85-9effe64c68f9_prank2.mp4', 'VIDEO', 'video/mp4', 1207749, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 21:01:32.683139'),

(26, 5, 6, 'Standar ganda wkwkkwkw', 'Asikin aja ', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\eb8f085a-168e-41f1-91ae-1e2d9c93cc9e_bapack2.mp4', '/uploads/memes/eb8f085a-168e-41f1-91ae-1e2d9c93cc9e_bapack2.mp4', 'VIDEO', 'video/mp4', 1319026, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 21:04:01.602692'),

(27, 5, 9, 'WAHAHAHAHA', 'Ko bisa sih mang', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\d00d8f0c-a40c-4d59-8420-16813369dda8_random6.mp4', '/uploads/memes/d00d8f0c-a40c-4d59-8420-16813369dda8_random6.mp4', 'VIDEO', 'video/mp4', 5007181, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 21:04:49.545276'),

(28, 5, 6, 'Bapack-bapack banget jokesny', '', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\0b682981-446c-46a7-8bd8-9eda839f0a69_bapack-bapack.mp4', '/uploads/memes/0b682981-446c-46a7-8bd8-9eda839f0a69_bapack-bapack.mp4', 'VIDEO', 'video/mp4', 1324610, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 21:06:07.57121'),

(29, 5, 5, 'HMMM', '', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\3ff987a8-cda6-4878-87b3-1389baf2a644_monkey1.gif', '/uploads/memes/3ff987a8-cda6-4878-87b3-1389baf2a644_monkey1.gif', 'GIF', 'image/gif', 351997, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 21:06:46.391296'),

(30, 5, 9, 'WKWKKWKWKWKKW', 'mirip di stiker stiker', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\6ff02d58-0cca-4894-93e7-8e4b3b3bd066_random3.mp4', '/uploads/memes/6ff02d58-0cca-4894-93e7-8e4b3b3bd066_random3.mp4', 'VIDEO', 'video/mp4', 651810, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 21:07:56.337364'),

(31, 5, NULL, 'Bisa bisanya dia kej gitu', 'kalem ga sih bg', 'C:\Phil\IF\Sem 5\PBW\Tubes\pbw_tubes\sync\src\main\resources\static\uploads\memes\f59c745e-a8c1-43ae-9fc0-3cd0d15f42db_relateable2.mp4', '/uploads/memes/f59c745e-a8c1-43ae-9fc0-3cd0d15f42db_relateable2.mp4', 'VIDEO', 'video/mp4', 3412977, floor(random() * (3000-5+1) + 5)::int, 0, (random() > 0.8), true, '2025-12-14 21:08:46.078992');


INSERT INTO comments (
  id,
  user_id,
  meme_id,
  content,
  upvote_count,
  media_file_path,
  media_file_url,
  media_type,
  is_active,
  created_at
) VALUES
(
  3, 3, 16, NULL,
  FLOOR(random() * 1001),
  'C:\\Phil\\IF\\Sem 5\\PBW\\Tubes\\pbw_tubes\\sync\\src\\main\\resources\\static\\uploads\\comments\\c196d2cf-dcca-4a90-a291-3eddda3c3fbb_shaq.gif',
  '/uploads/comments/c196d2cf-dcca-4a90-a291-3eddda3c3fbb_shaq.gif',
  'GIF',
  TRUE,
  '2025-12-14 20:48:17.344211'
),
(
  4, 3, 14, 'harusnya ada besi jatoh ga sih',
  FLOOR(random() * 1001),
  NULL, NULL, NULL,
  TRUE,
  '2025-12-14 20:48:37.673909'
),
(
  6, 3, 6, 'masih bisa tidur lah',
  FLOOR(random() * 1001),
  NULL, NULL, NULL,
  TRUE,
  '2025-12-14 20:48:57.962293'
),
(
  7, 3, 7, 'IH TAKOETNYA',
  FLOOR(random() * 1001),
  NULL, NULL, NULL,
  TRUE,
  '2025-12-14 20:49:14.019554'
),
(
  5, 3, 9, 'HAHAHAHAHAHA',
  FLOOR(random() * 1001),
  NULL, NULL, NULL,
  TRUE,
  '2025-12-14 20:48:47.924697'
),
(
  1, 2, 3, 'Tengok la tu hah ',
  FLOOR(random() * 1001),
  'C:\\Phil\\IF\\Sem 5\\PBW\\Tubes\\pbw_tubes\\sync\\src\\main\\resources\\static\\uploads\\comments\\c1a4892b-4114-47a6-90af-0890e3c2112d_kucing3.gif',
  '/uploads/comments/c1a4892b-4114-47a6-90af-0890e3c2112d_kucing3.gif',
  'GIF',
  TRUE,
  '2025-12-14 20:39:34.381815'
),
(
  8, 4, 3, 'wadawww',
  FLOOR(random() * 1001),
  NULL, NULL, NULL,
  TRUE,
  '2025-12-14 20:54:52.702214'
),
(
  9, 4, 4, NULL,
  FLOOR(random() * 1001),
  'C:\\Phil\\IF\\Sem 5\\PBW\\Tubes\\pbw_tubes\\sync\\src\\main\\resources\\static\\uploads\\comments\\7608fabf-21af-4924-9a35-257cea1a99e4_waduh.gif',
  '/uploads/comments/7608fabf-21af-4924-9a35-257cea1a99e4_waduh.gif',
  'GIF',
  TRUE,
  '2025-12-14 20:55:16.779676'
),
(
  10, 4, 2, NULL,
  FLOOR(random() * 1001),
  'C:\\Phil\\IF\\Sem 5\\PBW\\Tubes\\pbw_tubes\\sync\\src\\main\\resources\\static\\uploads\\comments\\b4948c1e-a867-4ac2-aaa2-08656f6e1323_kucing2.gif',
  '/uploads/comments/b4948c1e-a867-4ac2-aaa2-08656f6e1323_kucing2.gif',
  'GIF',
  TRUE,
  '2025-12-14 20:55:32.98772'
),
(
  2, 2, 5, '🤣🤣🤣🤣🤣',
  FLOOR(random() * 1001),
  NULL, NULL, NULL,
  TRUE,
  '2025-12-14 20:40:01.004574'
),
(
  14, 4, 24, 'hah siapa tu wkkwkw',
  FLOOR(random() * 1001),
  NULL, NULL, NULL,
  TRUE,
  '2025-12-14 21:00:36.720892'
),
(
  15, 4, 24, NULL,
  FLOOR(random() * 1001),
  'C:\\Phil\\IF\\Sem 5\\PBW\\Tubes\\pbw_tubes\\sync\\src\\main\\resources\\static\\uploads\\comments\\6c1d95de-7a66-4d5e-b4c1-8b44736a67a8_speed2.gif',
  '/uploads/comments/6c1d95de-7a66-4d5e-b4c1-8b44736a67a8_speed2.gif',
  'GIF',
  TRUE,
  '2025-12-14 21:00:43.791021'
),
(
  12, 1, 24, 'No hoax no tipu tipu',
  FLOOR(random() * 1001),
  NULL, NULL, NULL,
  TRUE,
  '2025-12-14 20:58:29.001946'
),
(
  13, 1, 24, 'no gimmic',
  FLOOR(random() * 1001),
  NULL, NULL, NULL,
  TRUE,
  '2025-12-14 20:58:34.108092'
),
(
  11, 1, 24, 'Kisah nyata ya ini',
  FLOOR(random() * 1001),
  NULL, NULL, NULL,
  TRUE,
  '2025-12-14 20:58:20.254289'
),
(
  16, 5, 24, 'nokomen',
  FLOOR(random() * 1001),
  NULL, NULL, NULL,
  TRUE,
  '2025-12-14 21:03:14.724088'
),
(
  17, 2, 24, 'WKWKWKKWKW SIAPA YA',
  FLOOR(random() * 1001),
  'C:\\Phil\\IF\\Sem 5\\PBW\\Tubes\\pbw_tubes\\sync\\src\\main\\resources\\static\\uploads\\comments\\95a2cfdf-ae86-4316-9dd4-b9470bcec0e0_nobrain.jpg',
  '/uploads/comments/95a2cfdf-ae86-4316-9dd4-b9470bcec0e0_nobrain.jpg',
  'IMAGE',
  TRUE,
  '2025-12-14 21:10:01.724806'
),
(
  18, 5, 14, NULL,
  FLOOR(random() * 1001),
  'C:\\Phil\\IF\\Sem 5\\PBW\\Tubes\\pbw_tubes\\sync\\src\\main\\resources\\static\\uploads\\comments\\970b1774-9a26-4a63-b7d9-97da0d62c417_bukaKulkas.gif',
  '/uploads/comments/970b1774-9a26-4a63-b7d9-97da0d62c417_bukaKulkas.gif',
  'GIF',
  TRUE,
  '2025-12-14 21:13:17.744535'
),
(
  19, 5, 24, 'aku nonton aja',
  FLOOR(random() * 1001),
  'C:\\Phil\\IF\\Sem 5\\PBW\\Tubes\\pbw_tubes\\sync\\src\\main\\resources\\static\\uploads\\comments\\58e82c9b-2dd0-4cad-bc53-364ab7f40e85_ronaldo.gif',
  '/uploads/comments/58e82c9b-2dd0-4cad-bc53-364ab7f40e85_ronaldo.gif',
  'GIF',
  TRUE,
  '2025-12-14 21:17:25.240175'
),
(
  20, 3, 24, 'siapa dah ',
  FLOOR(random() * 1001),
  'C:\\Phil\\IF\\Sem 5\\PBW\\Tubes\\pbw_tubes\\sync\\src\\main\\resources\\static\\uploads\\comments\\be10a616-4795-4b50-8043-5ed8d46f1544_speed.gif',
  '/uploads/comments/be10a616-4795-4b50-8043-5ed8d46f1544_speed.gif',
  'GIF',
  TRUE,
  '2025-12-14 21:18:07.870805'
);

INSERT INTO tags (id, name) VALUES
(1, 'reporter'),
(2, 'tv'),
(3, 'lucu'),
(4, 'fyp'),
(5, 'fyp:)'),
(6, 'abcdeg'),
(7, 'tengokla'),
(8, 'ihtakoetnya'),
(9, 'pertamina'),
(10, 'bahlil'),
(11, 'bocah afrika'),
(12, 'kocak'),
(13, 'darkhumor'),
(14, 'coki'),
(15, 'tretan'),
(16, 'adri'),
(17, 'sks'),
(18, 'akubanget'),
(20, 'rezaauditore'),
(21, 'valak'),
(22, 'serem'),
(23, 'berita'),
(24, 'terkini'),
(25, 'cnbc'),
(27, 'lucuflix'),
(35, 'kristen'),
(36, 'katolik'),
(37, 'agama'),
(39, 'xpander'),
(40, 'sportscar'),
(41, 'tabrak'),
(42, 'prank'),
(43, 'makanan'),
(44, 'aneh'),
(45, 'relateable'),
(46, 'sticker'),
(47, 'wa'),
(48, 'doksli'),
(49, 'fokus'),
(51, 'jatoh'),
(52, 'bandkocak'),
(53, 'gitaris'),
(54, 'musik'),
(55, 'gnr'),
(56, 'slash'),
(57, 'axlrose'),
(58, 'winner'),
(59, 'mentality'),
(61, 'politik'),
(62, '2024'),
(63, 'dance'),
(64, 'nyanyi'),
(65, 'nari'),
(66, 'duduk'),
(67, 'azriel'),
(68, 'adriana'),
(69, 'hahaha'),
(73, 'pbw'),
(75, 'aseli'),
(77, 'skateboard'),
(79, 'receh'),
(80, 'funeral'),
(81, 'funny'),
(82, 'random'),
(84, 'ga nyangka'),
(85, 'monke'),
(87, 'stiker'),
(88, 'kodok'),
(90, 'china');

INSERT INTO meme_tags (meme_id, tag_id) VALUES
(1,1),
(1,2),
(1,3),

(2,4),
(2,5),
(2,6),

(3,7),
(3,8),

(4,9),
(4,10),
(4,11),

(5,12),
(5,13),
(5,14),
(5,15),
(5,16),

(6,17),
(6,18),
(6,4),

(7,20),
(7,21),
(7,22),

(8,23),
(8,24),
(8,25),
(8,4),

(9,27),
(9,12),
(9,14),
(9,15),

(10,3),
(10,4),
(10,12),

(11,4),
(11,35),
(11,36),
(11,37),
(11,3),

(12,39),
(12,40),
(12,41),

(13,42),
(13,43),

(14,44),
(14,45),

(15,46),
(15,47),
(15,48),

(16,49),
(16,43),
(16,51),

(17,52),
(17,53),

(18,54),
(18,55),
(18,56),
(18,57),

(19,58),
(19,59),

(20,45),
(20,61),
(20,62),

(21,63),
(21,64),
(21,65),
(21,66),

(22,67),
(22,68),

(23,69),
(23,12),
(23,47),

(24,45),
(24,73),
(24,3),
(24,75),

(25,42),
(25,77),

(26,3),
(26,79),

(27,80),
(27,81),

(28,82),
(28,3),
(28,84),

(29,85),
(29,47),

(30,87),
(30,88),

(31,3),
(31,90),
(31,4);


INSERT INTO saved_memes (user_id, meme_id, created_at) VALUES
(2, 5,  '2025-12-14 20:43:45.436594'),
(2, 3,  '2025-12-14 20:43:46.408063'),
(2, 11, '2025-12-14 20:43:48.241804'),
(2, 14, '2025-12-14 20:43:49.976759'),
(2, 15, '2025-12-14 20:43:51.68249'),

(3, 9,  '2025-12-14 20:46:42.926219'),
(3, 13, '2025-12-14 20:46:43.810802'),
(3, 10, '2025-12-14 20:46:52.681457'),
(3, 6,  '2025-12-14 20:48:59.368227'),

(4, 3,  '2025-12-14 20:54:53.393882'),
(4, 19, '2025-12-14 20:54:59.754383'),

(1, 24, '2025-12-14 20:58:20.999359'),

(3, 15, '2025-12-14 21:18:20.238569'),
(3, 29, '2025-12-14 21:18:21.406204'),
(3, 31, '2025-12-14 21:18:22.454978'),
(3, 24, '2025-12-14 21:18:24.726058'),
(3, 4,  '2025-12-14 21:18:26.033522'),
(3, 19, '2025-12-14 21:18:27.902268');

INSERT INTO comment_votes (user_id, comment_id, created_at) VALUES 
(1, 1, NOW()), (1, 3, NOW()), (1, 5, NOW()), (1, 8, NOW()), (1, 12, NOW()), (1, 15, NOW()), (1, 20, NOW()),

(2, 2, NOW()), (2, 3, NOW()), (2, 4, NOW()), (2, 9, NOW()), (2, 10, NOW()), (2, 18, NOW()), (2, 19, NOW()),

(3, 1, NOW()), (3, 5, NOW()), (3, 6, NOW()), (3, 7, NOW()), (3, 14, NOW()), (3, 16, NOW()), (3, 17, NOW()),

(4, 2, NOW()), (4, 4, NOW()), (4, 8, NOW()), (4, 11, NOW()), (4, 13, NOW()), (4, 15, NOW()), (4, 20, NOW()),

(5, 3, NOW()), (5, 6, NOW()), (5, 9, NOW()), (5, 10, NOW()), (5, 12, NOW()), (5, 14, NOW()), (5, 19, NOW())
ON CONFLICT (user_id, comment_id) DO NOTHING;

INSERT INTO votes (user_id, meme_id, vote_value, created_at) VALUES 
(1, 24, 1, NOW()), (1, 5, 1, NOW()), (1, 10, 1, NOW()), (1, 15, 1, NOW()), (1, 20, 1, NOW()), (1, 25, 1, NOW()), (1, 30, 1, NOW()),

(2, 24, 1, NOW()), (2, 5, 1, NOW()), (2, 8, 1, NOW()), (2, 12, 1, NOW()), (2, 18, 1, NOW()), (2, 22, 1, NOW()), (2, 28, 1, NOW()),

(3, 24, 1, NOW()), (3, 2, 1, NOW()), (3, 3, 1, NOW()), (3, 4, 1, NOW()), (3, 5, 1, NOW()), (3, 10, 1, NOW()), (3, 20, 1, NOW()), (3, 31, 1, NOW()),

(4, 24, 1, NOW()), (4, 7, 1, NOW()), (4, 8, 1, NOW()), (4, 9, 1, NOW()), (4, 10, 1, NOW()), (4, 11, 1, NOW()), (4, 12, 1, NOW()),

(5, 24, 1, NOW()), (5, 16, 1, NOW()), (5, 17, 1, NOW()), (5, 18, 1, NOW()), (5, 19, 1, NOW()), (5, 20, 1, NOW()), (5, 21, 1, NOW())
ON CONFLICT (user_id, meme_id) DO NOTHING;



SELECT * FROM CATEGORIES
SELECT * FROM USERS
SELECT * FROM MEMES
SELECT * FROM COMMENTS
SELECT * FROM COMMENT_VOTES
SELECT * FROM VOTES

