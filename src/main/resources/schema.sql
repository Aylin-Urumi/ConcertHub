CREATE TABLE IF NOT EXISTS users (
 id bigserial primary key, full_name varchar(100) not null, email varchar(255) unique not null,
 password_hash varchar(255) not null, role varchar(20) not null, created_at timestamptz not null
);
CREATE TABLE IF NOT EXISTS concerts (
 id bigserial primary key, name varchar(150) not null, artist varchar(150) not null,
 venue varchar(200) not null, starts_at timestamptz not null, status varchar(20) not null,
 standard_price numeric(12,2) not null check(standard_price>0), vip_price numeric(12,2) not null check(vip_price>0),
 artwork integer not null
);
CREATE TABLE IF NOT EXISTS seats (
 id bigserial primary key, concert_id bigint not null references concerts, code varchar(20) not null,
 category varchar(20) not null, status varchar(20) not null, enabled boolean not null,
 constraint uq_concert_seat_code unique(concert_id,code)
);
CREATE TABLE IF NOT EXISTS reservations (
 id uuid primary key, owner_id bigint not null references users, seat_id bigint not null references seats,
 expires_at timestamptz not null, base_price numeric(12,2) not null, early boolean not null, active boolean not null
);
CREATE UNIQUE INDEX IF NOT EXISTS uq_current_hold ON reservations(seat_id) WHERE active;
CREATE INDEX IF NOT EXISTS expiry ON reservations(expires_at) WHERE active;
CREATE TABLE IF NOT EXISTS payments (
 id bigserial primary key, owner_id bigint not null references users, total numeric(12,2) not null, provider varchar(30) not null
);
CREATE TABLE IF NOT EXISTS tickets (
 id bigserial primary key, dtype varchar(31) not null, qr_key uuid not null unique,
 reservation_id uuid not null unique references reservations, seat_id bigint not null references seats,
 payment_id bigint not null references payments, paid_price numeric(12,2) not null, status varchar(20) not null
);
CREATE UNIQUE INDEX IF NOT EXISTS uq_active_ticket_seat ON tickets(seat_id) WHERE status='ACTIVE';
CREATE TABLE IF NOT EXISTS notifications (
 id bigserial primary key, owner_id bigint not null references users, message varchar(255) not null, created_at timestamptz not null
);
