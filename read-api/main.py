
from fastapi import FastAPI, Depends, Query, HTTPException
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import text

from database import get_db

app = FastAPI(
    title="RepoSpec Read API",
    version="1.0.0"
)


@app.get("/")
async def health():
    return {
        "service": "RepoSpec Read API",
        "status": "running"
    }


@app.get("/api/v1/repositories")
async def get_public_repositories(
    page: int = Query(default=1, ge=1),
    size: int = Query(default=100, ge=1, le=100),
    db: AsyncSession = Depends(get_db)
):
    try:
        offset = (page - 1) * size

        query = text("""
            SELECT
                id,
                user_id,
                github_repository_id,
                name,
                full_name,
                description,
                html_url,
                created_at,
                updated_at
            FROM github_repositories
            WHERE is_private = FALSE
            ORDER BY updated_at DESC
            LIMIT :limit
            OFFSET :offset
        """)

        result = await db.execute(
            query,
            {
                "limit": size,
                "offset": offset
            }
        )

        repositories = [
            dict(row)
            for row in result.mappings().all()
        ]

        return {
            "page": page,
            "size": size,
            "count": len(repositories),
            "repositories": repositories
        }

    except Exception:
        import logging
        logging.exception("Unable to fetch repositories")

        raise HTTPException(
            status_code=500,
            detail="Unable to fetch repositories"
        )


@app.get("/api/v1/repositories/{repository_id}")
async def get_repository(
    repository_id: str,
    db: AsyncSession = Depends(get_db)
):
    query = text("""
        SELECT
            id,
            user_id,
            github_repository_id,
            name,
            full_name,
            description,
            html_url,
            created_at,
            updated_at
        FROM github_repositories
        WHERE id = :repository_id
          AND is_private = FALSE
    """)

    result = await db.execute(
        query,
        {"repository_id": repository_id}
    )

    repository = result.mappings().first()

    if repository is None:
        raise HTTPException(
            status_code=404,
            detail="Repository not found"
        )

    return dict(repository)
