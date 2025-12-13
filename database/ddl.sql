-- pastiin udah ada database 'pbw_tubes' di lokal dan execute query dibawah ini 'pbw_tubes'

DROP TABLE IF EXISTS saved_memes CASCADE;
DROP TABLE IF EXISTS meme_tags CASCADE;
DROP TABLE IF EXISTS tags CASCADE;
DROP TABLE IF EXISTS comment_votes CASCADE;
DROP TABLE IF EXISTS comments CASCADE;
DROP TABLE IF EXISTS votes CASCADE;
DROP TABLE IF EXISTS memes CASCADE;
DROP TABLE IF EXISTS categories CASCADE;
DROP TABLE IF EXISTS users CASCADE;

DROP TYPE IF EXISTS comment_media_type CASCADE;
DROP TYPE IF EXISTS media_type CASCADE;
DROP TYPE IF EXISTS user_role CASCADE;


-- bikin hanya 'member' ato 'moderator' yang valid untuk user_role (gabisa dimasukkin apapun selain itu) 
-- do, begin, sama exception tuh kaya try catchnya lah soalnya kalo udah pernah dibuat ga bisa dibuat lagi 
DO $$ BEGIN
    CREATE TYPE user_role AS ENUM ('MEMBER', 'MODERATOR');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;


-- bikin hanya 'image' ato 'gif' ato 'video' yang valid untuk media_type (gabisa dimasukkin apapun selain itu) 
-- do, begin, sama exception tuh kaya try catchnya lah soalnya kalo udah pernah dibuat ga bisa dibuat lagi 
DO $$ BEGIN
    CREATE TYPE media_type AS ENUM ('IMAGE', 'GIF', 'VIDEO');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;


-- bikin hanya 'image' ato 'gif' yang valid untuk comment_media_type (gabisa dimasukkin apapun selain itu) 
-- do, begin, sama exception tuh kaya try catchnya lah soalnya kalo udah pernah dibuat ga bisa dibuat lagi 
DO $$ BEGIN
    CREATE TYPE comment_media_type AS ENUM ('IMAGE', 'GIF');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

-- tabel user 
CREATE TABLE users (
    id SERIAL PRIMARY KEY, -- serial tuh buat autoincrement   
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,-- passwordnya dienkripsi nanti pake bcrypt di backend 
    role user_role NOT NULL DEFAULT 'MEMBER',
    full_name VARCHAR(100),
    profile_pic VARCHAR(255) DEFAULT '/assets/PP.jpg', 
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

--kategori meme misal 'kucing', 'politik', 'absurb', dll
CREATE TABLE categories (
    id SERIAL PRIMARY KEY, 
    name VARCHAR(50) NOT NULL UNIQUE,
    description TEXT
);

CREATE TABLE memes (
    id SERIAL PRIMARY KEY, -- buat autoincrement tapi biar bisa banyak 
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE, --delete cascade tuh biar kalo diuser dihapus maka memenya juga dihapus
    category_id INTEGER REFERENCES categories(id) ON DELETE SET NULL, --delete set null tuh biar kalo di categories dihapus maka di meme di set null
    title VARCHAR(150) NOT NULL,
    caption TEXT,
    
    -- info file media meme
    file_path VARCHAR(255) NOT NULL, -- file path di server mis "uploads/meme_xyz.mp4"
    file_url VARCHAR(255) NOT NULL, -- file di URL publik: "/api/files/meme_xyz.mp4"
    media_type media_type NOT NULL, -- tipe media 'images', 'gif', ato 'video'
    content_type VARCHAR(50), -- intinya sih tipe apa file extensionnya misal image/png, video/mp4, video/wav
    file_size BIGINT, -- satuan :  bytes, biar ga usah baca ukuran file 1 - 1 tapi udah ada datanya di db
    
    -- statistik video (biar ga banyak query join, buat mempercepat query)
    upvote_count INTEGER DEFAULT 0, 
    downvote_count INTEGER DEFAULT 0,
    comment_count INTEGER DEFAULT 0,

    is_locked BOOLEAN DEFAULT FALSE, --  buat fitur lock komentar oleh admint 

    is_active BOOLEAN DEFAULT TRUE, -- buat soft delete 

    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE votes (
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    meme_id INTEGER NOT NULL REFERENCES memes(id) ON DELETE CASCADE,
    vote_value SMALLINT NOT NULL CHECK (vote_value IN (1, -1)), -- yang valid cuman 1 (upvote) sama -1 (downvote)
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- kasi constrain pk biar tiap user cuma bisa voting sekali doang di satu meme
    PRIMARY KEY (user_id, meme_id)
);


CREATE TABLE comments (
    id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    meme_id INTEGER NOT NULL REFERENCES memes(id) ON DELETE CASCADE,
    content TEXT,

    upvote_count INTEGER DEFAULT 0,  --berapa yang upvote komen tsb biar ga usah join banyak banyak
    media_file_path VARCHAR(255),   --dimana file di server di taruh
    media_file_url VARCHAR(255),    --link url publik yang bisa diakses orang, biar orang ga "ngacak-ngacak" di folder lokal server(security)
    media_type comment_media_type, --gif atau image

    is_active BOOLEAN DEFAULT FALSE, --  buat fitur lock komentar oleh admint 
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE comment_votes (
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    comment_id INTEGER NOT NULL REFERENCES comments(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- pk nya gabungan user_id dan comment_id harus unik, biar ga bisa dilike terus terusan sama orang yang sama
    PRIMARY KEY (user_id, comment_id)
);



CREATE TABLE tags ( --buat meme bedasarkan tag (caption ato komen ) (?) misal #lucu #kucing 
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- tabel relational antara meme dengan tag (bisa many to many)
CREATE TABLE meme_tags ( 
    meme_id INTEGER REFERENCES memes(id) ON DELETE CASCADE,
    tag_id INTEGER REFERENCES tags(id) ON DELETE CASCADE,
    PRIMARY KEY (meme_id, tag_id)
);

-- indexing biar mempercepat query trending sama Filter
CREATE INDEX idx_memes_created_at ON memes(created_at);
CREATE INDEX idx_memes_stats ON memes(upvote_count DESC); 
CREATE INDEX idx_votes_meme ON votes(meme_id);

CREATE TABLE saved_memes (
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    meme_id INTEGER NOT NULL REFERENCES memes(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    PRIMARY KEY (user_id, meme_id)
);

CREATE INDEX idx_saved_memes_user ON saved_memes(user_id);