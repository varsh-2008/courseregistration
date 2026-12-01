"""Serialization and validation helpers for CourseHub."""

import re
from typing import Any, Dict, Optional

EMAIL_REGEX = re.compile(r"^[^@\s]+@[^@\s]+\.[^@\s]+$")


def validate_email(email: str) -> bool:
    return bool(email and EMAIL_REGEX.match(email.strip()))


def serialize_user(row: Any) -> Optional[Dict[str, Any]]:
    if row is None:
        return None
    return {
        "id": row["id"],
        "name": row["name"],
        "email": row["email"],
        "role": row["role"],
        "created_at": row["created_at"],
    }


def serialize_course(row: Any) -> Optional[Dict[str, Any]]:
    if row is None:
        return None
    capacity = int(row["capacity"])
    enrolled = int(row["enrolled_count"])
    return {
        "id": row["id"],
        "title": row["title"],
        "description": row["description"],
        "instructor": row["instructor"],
        "category": row["category"],
        "duration": row["duration"],
        "difficulty": row["difficulty"],
        "price": float(row["price"]),
        "rating": float(row["rating"]),
        "enrolled_count": enrolled,
        "capacity": capacity,
        "seats_remaining": max(0, capacity - enrolled),
        "is_full": enrolled >= capacity,
        "modules_count": int(row["modules_count"]),
        "image_color": row["image_color"],
        "created_at": row["created_at"],
    }
