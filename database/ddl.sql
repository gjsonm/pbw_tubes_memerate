-- pastiin udah ada database 'pbw_tubes' di lokal dan execute query dibawah ini 'pbw_tubes'

-- bikin hanya 'member' ato 'moderator' yang valid untuk user_role (gabisa dimasukkin apapun selain itu) 
CREATE TYPE user_role AS ENUM ('MEMBER', 'MODERATOR');


-- bikin hanya 'image' ato 'gif' ato 'video' yang valid untuk meida_type (gabisa dimasukkin apapun selain itu) 
CREATE TYPE media_type AS ENUM ('IMAGE', 'GIF', 'VIDEO');

-- tabel user 
CREATE TABLE users (
    id SERIAL PRIMARY KEY, -- serial tuh buat autoincrement   
    username VARCHAR(50) NOT NULL UNIQUE, 
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL, -- passwordnya dienkripsi nanti pake bcrypt di backend 
    role user_role NOT NULL DEFAULT 'MEMBER',
    full_name VARCHAR(100),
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
    id BIGSERIAL PRIMARY KEY, -- buat autoincrement tapi biar bisa banyak 
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE, --delete cascade tuh biar kalo diuser dihapus maka memenya juga dihapus
    category_id INTEGER REFERENCES categories(id) ON DELETE SET NULL, --delete set null tuh biar kalo di categories dihapus maka di meme di set null
    title VARCHAR(150) NOT NULL,
    caption TEXT,
    
    -- info file media meme
    file_path VARCHAR(255) NOT NULL, -- file path di lokal mis "2023/10/meme_xyz.mp4"
    file_url VARCHAR(255) NOT NULL, -- file di URL publik: "/api/files/meme_xyz.mp4"
    media_type media_type NOT NULL, -- tipe media 'images', 'gif', ato 'video'
    content_type VARCHAR(50), -- intinya sih tipe apa file extensionnya misal image/png, video/mp4, video/wav
    file_size BIGINT, -- satuan :  bytes, biar ga usah baca ukuran file 1 - 1 tapi udah ada datanya di db
    
    -- statistik video (biar ga banyak query join, buat mempercepat query)
    upvote_count INTEGER DEFAULT 0, 
    downvote_count INTEGER DEFAULT 0,
    comment_count INTEGER DEFAULT 0,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE votes (
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    meme_id BIGINT NOT NULL REFERENCES memes(id) ON DELETE CASCADE,
    vote_value SMALLINT NOT NULL CHECK (vote_value IN (1, -1)), -- yang valid cuman 1 (upvote) sama -1 (downvote)
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- kasi constrain pk biar tiap user cuma bisa voting sekali doang di satu meme
    PRIMARY KEY (user_id, meme_id)
);


CREATE TABLE comments (
    id BIGSERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    meme_id BIGINT NOT NULL REFERENCES memes(id) ON DELETE CASCADE,
    content TEXT NOT NULL,
    is_locked BOOLEAN DEFAULT FALSE, --  buat fitur lock komentar oleh admint 
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tags ( --buat meme bedasarkan tag (caption ato komen ) (?) misal #lucu #kucing 
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- tabel relational antara meme dengan tag (bisa many to many)
CREATE TABLE meme_tags ( 
    meme_id BIGINT REFERENCES memes(id) ON DELETE CASCADE,
    tag_id INTEGER REFERENCES tags(id) ON DELETE CASCADE,
    PRIMARY KEY (meme_id, tag_id)
);

-- indexing biar mempercepat query trending sama Filter
CREATE INDEX idx_memes_created_at ON memes(created_at);
CREATE INDEX idx_memes_stats ON memes(upvote_count DESC); 
CREATE INDEX idx_votes_meme ON votes(meme_id);