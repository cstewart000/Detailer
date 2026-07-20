# Detailer

Java app (Spring Boot) that uploads **DWG / DXF / PDF** drawings, strips title-block content, extracts details into **attributed DXF** files, and lets you **search by tags** for download.

Surfaces: **OpenAPI 3 REST API**, **web UI**, and **CLI**. Persistence via **H2** (local) or **PostgreSQL** (Railway).

> Note: “OpenOPI” in the brief is implemented as **OpenAPI** compliance (`/v3/api-docs`, Swagger UI).

## Quick start (local)

```bash
export PATH="$PWD/apache-maven-3.9.9/bin:$PATH"   # if using bundled Maven
mvn -DskipTests package
java -jar target/detailer-1.0.0.jar
```

- Web UI: http://localhost:8080  
- OpenAPI UI: http://localhost:8080/swagger-ui.html  
- CLI (no server): `java -jar target/detailer-1.0.0.jar cli upload samples/sample-detail.dxf`

## CLI

```bash
java -jar target/detailer-1.0.0.jar cli upload path/to/file.pdf
java -jar target/detailer-1.0.0.jar cli search beam
java -jar target/detailer-1.0.0.jar cli search --tag bolt
java -jar target/detailer-1.0.0.jar cli download <detail-id> -o out.dxf
```

## API

| Method | Path | Purpose |
|--------|------|---------|
| POST | `/api/v1/sources` | multipart upload (`file`) |
| GET | `/api/v1/sources` | list sources |
| GET | `/api/v1/details?q=` | search |
| GET | `/api/v1/details?tag=` | tag search |
| GET | `/api/v1/details/{id}/download` | attributed DXF |

## Extraction model

1. **PDF** — per-page text via PDFBox; title-block phrases filtered.  
2. **DXF** — entities parsed; layers/text matching title-block heuristics dropped; grouped by layer.  
3. **DWG** — converted with LibreDWG `dwg2dxf` (installed in Docker image), then same as DXF.  
4. Each detail is written as DXF with `DETAIL_META` **ATTRIB**s: `SOURCE_FILE`, `SOURCE_ID`, `DETAIL_ID`, `TITLE`, `CONTENT`, `TAGS`, `METADATA`, `UPLOADED_AT`.

## Railway

1. Create a Railway project; add a **PostgreSQL** plugin and a **volume** mounted at `/data`.  
2. Deploy from this repo (Dockerfile / `railway.toml`).  
3. Env: `DATABASE_URL` (from Postgres), `PORT` (Railway), optional `STORAGE_DIR=/data/uploads`, `EXTRACT_DIR=/data/extracted`.  
4. Entrypoint rewrites `postgres://` → JDBC automatically.

```bash
railway up
```

## Architecture

```
Upload → Storage → ExtractionPipeline → Detail (+ tags) → Attributed DXF
                              ↓
                     SearchService / OpenAPI / Web / CLI
```
