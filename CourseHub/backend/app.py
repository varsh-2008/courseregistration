"""Main Flask Application entrypoint for CourseHub."""

import os
from flask import Flask, jsonify
from flask_cors import CORS

from database import init_db
from routes.admin_routes import admin_bp
from routes.auth_routes import auth_bp
from routes.course_routes import course_bp
from routes.dsa_routes import dsa_bp
from routes.enrollment_routes import enrollment_bp


def create_app() -> Flask:
    app = Flask(__name__)
    app.secret_key = os.environ.get("COURSEHUB_SECRET_KEY", "coursehub-dev-secret-key-2026")
    app.config["SESSION_COOKIE_SAMESITE"] = "Lax"
    app.config["SESSION_COOKIE_HTTPONLY"] = True

    CORS(
        app,
        supports_credentials=True,
        origins=["http://localhost:5173", "http://127.0.0.1:5173"],
    )

    init_db()

    app.register_blueprint(auth_bp)
    app.register_blueprint(course_bp)
    app.register_blueprint(enrollment_bp)
    app.register_blueprint(admin_bp)
    app.register_blueprint(dsa_bp)

    @app.get("/api/health")
    def health():
        return jsonify({"status": "ok", "service": "CourseHub Flask API"}), 200

    return app


app = create_app()

if __name__ == "__main__":
    print("Starting CourseHub Flask API on http://127.0.0.1:5000")
    app.run(host="127.0.0.1", port=5000, debug=True)
