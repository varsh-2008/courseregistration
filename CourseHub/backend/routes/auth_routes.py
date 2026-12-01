"""Authentication routes for CourseHub (Register, Login, Logout, Current User)."""

from datetime import datetime, timezone
from functools import wraps
from flask import Blueprint, jsonify, request, session
from werkzeug.security import check_password_hash, generate_password_hash

from database import get_connection
from models import serialize_user, validate_email

auth_bp = Blueprint("auth", __name__, url_prefix="/api/auth")


def login_required(fn):
    @wraps(fn)
    def wrapper(*args, **kwargs):
        if "user_id" not in session:
            return jsonify({"error": "Authentication required. Please log in."}), 401
        return fn(*args, **kwargs)

    return wrapper


def admin_required(fn):
    @wraps(fn)
    def wrapper(*args, **kwargs):
        if "user_id" not in session:
            return jsonify({"error": "Authentication required."}), 401
        if session.get("role") != "admin":
            return jsonify({"error": "Administrator privileges required."}), 403
        return fn(*args, **kwargs)

    return wrapper


@auth_bp.post("/register")
def register():
    data = request.get_json(silent=True) or {}
    name = str(data.get("name", "")).strip()
    email = str(data.get("email", "")).strip().lower()
    password = str(data.get("password", ""))

    if len(name) < 2:
        return jsonify({"error": "Full name must be at least 2 characters."}), 400
    if not validate_email(email):
        return jsonify({"error": "Please enter a valid email address."}), 400
    if len(password) < 6:
        return jsonify({"error": "Password must be at least 6 characters long."}), 400

    conn = get_connection()
    try:
        existing = conn.execute("SELECT id FROM users WHERE email = ?", (email,)).fetchone()
        if existing:
            return jsonify({"error": "An account with this email already exists."}), 409

        now = datetime.now(timezone.utc).isoformat()
        password_hash = generate_password_hash(password)
        cursor = conn.execute(
            "INSERT INTO users (name, email, password_hash, role, created_at) VALUES (?, ?, ?, 'student', ?)",
            (name, email, password_hash, now),
        )
        conn.commit()
        user_row = conn.execute("SELECT * FROM users WHERE id = ?", (cursor.lastrowid,)).fetchone()
        user = serialize_user(user_row)

        session.clear()
        session["user_id"] = user["id"]
        session["role"] = user["role"]
        return jsonify({"message": "Account created successfully.", "user": user}), 201
    finally:
        conn.close()


@auth_bp.post("/login")
def login():
    data = request.get_json(silent=True) or {}
    email = str(data.get("email", "")).strip().lower()
    password = str(data.get("password", ""))

    if not validate_email(email) or not password:
        return jsonify({"error": "Valid email and password are required."}), 400

    conn = get_connection()
    try:
        user_row = conn.execute("SELECT * FROM users WHERE email = ?", (email,)).fetchone()
        if user_row is None or not check_password_hash(user_row["password_hash"], password):
            return jsonify({"error": "Invalid email or password."}), 401

        user = serialize_user(user_row)
        session.clear()
        session["user_id"] = user["id"]
        session["role"] = user["role"]
        return jsonify({"message": "Logged in successfully.", "user": user}), 200
    finally:
        conn.close()


@auth_bp.post("/logout")
def logout():
    session.clear()
    return jsonify({"message": "Logged out successfully."}), 200


@auth_bp.get("/me")
def get_current_user():
    user_id = session.get("user_id")
    if not user_id:
        return jsonify({"user": None}), 200

    conn = get_connection()
    try:
        row = conn.execute("SELECT * FROM users WHERE id = ?", (user_id,)).fetchone()
        if row is None:
            session.clear()
            return jsonify({"user": None}), 200
        return jsonify({"user": serialize_user(row)}), 200
    finally:
        conn.close()
