# アプリ名
メモアプリ

# フレームワーク
Spring boot

# 依存関係
- Spring Web
- Spring Data JPA
- H2 Database
- Lombok
- Spring Boot Dev Tools
- Validation
- Spring Sequrity  

# 遷移図
写真入れる  
ルート login画面  

ヘッダー: logout &rarr; ログアウトしてからログイン画面へ  
サイドバー: 一覧 &rarr; home画面, 新規登録 &rarr; create  
login: 新規登録へ &rarr; registration画面  
registration: ログイン画面へ &rarr; login画面  
home: 新規登録 &rarr; create画面, 各メモのタイトル &rarr; show画面  
show: 編集 &rarr; edit画面, (home,create,delete)　  
create: 追加後 &rarr; home画面  
edit: 編集後 &rarr; show画面  

# テーブル

### users

| column     | type                       | options                       |  
| ---------- | -------------------------- | ----------------------------- |  
| id         | bigint(20), auto increment | not null, unique, primary_key |  
| name       | varchar(255)               | not null                      |  
| email      | varchar(255)               | not null                      |  
| password   | varchar(255)               | not null                      |  
| created_at | datetime(6)                | not null                      |  
| updated_at | datetime(6)                | not null                      |  


### notes

| column      | type                       | options                       |  
| ----------- | -------------------------- | ----------------------------- |  
| id          | bigint(20), auto increment | not null, unique, primary_key |  
| title       | varchar(255)               | not null                      |  
| content     | text                       | not null                      |  
| category_id | bigint(20)                 | not null, foreign_key         |  
| user_id     | bigint(20)                 | not null, foreign_key         |  
| created_at  | datetime(6)                | not null                      |  
| updated_at  | datetime(6)                | not null                      |  


### categories

| column     | type                       | options                       |  
| ---------- | -------------------------- | ----------------------------- |  
| id         | bigint(20), auto increment | not null, unique, primary_key |  
| name       | varchar(255)               | not null                      |  
| created_at | datetime(6)                | not null                      |  
| updated_at | datetime(6)                | not null                      |  



