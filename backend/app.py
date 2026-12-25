import json
import os
import urllib.request

import mysql.connector
from flask import Flask, jsonify, render_template, request

app = Flask(__name__)
CHECKER_URL = os.getenv("CHECKER_URL", "http://localhost:8081/check")


@app.get("/")
def home():
    return render_template("index.html")


@app.post("/api/check")
def check():
    message = str((request.get_json(silent=True) or {}).get("message", "")).strip()
    if not message:
        return jsonify(error="Paste a message first."), 400
    try:
        req = urllib.request.Request(CHECKER_URL, data=message[:2000].encode())
        with urllib.request.urlopen(req, timeout=3) as res:
            return jsonify(json.load(res))
    except OSError:
        return jsonify(error="The checker service is not running."), 503


@app.post("/api/report")
def report():
    data = request.get_json(silent=True) or {}
    kind = str(data.get("type", ""))[:40]
    details = str(data.get("details", "")).strip()[:1000]
    if not kind or not details:
        return jsonify(error="Fill in both fields."), 400
    try:
        db = mysql.connector.connect(
            host=os.getenv("DB_HOST", "localhost"),
            user=os.getenv("DB_USER", "root"),
            password=os.getenv("DB_PASSWORD", ""),
            database=os.getenv("DB_NAME", "cybersafe"),
        )
        try:
            cur = db.cursor()
            cur.execute("INSERT INTO reports (type, details) VALUES (%s, %s)", (kind, details))
            db.commit()
            return jsonify(id=cur.lastrowid)
        finally:
            db.close()
    except mysql.connector.Error:
        return jsonify(error="Database is not available."), 503


if __name__ == "__main__":
    app.run(port=int(os.getenv("PORT", "5050")))
