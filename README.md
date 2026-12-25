# CyberSafe: cyber crime awareness website

HTML5, CSS3, JavaScript, Python (Flask), Java (message checker), MySQL, Docker.

## Run with Docker
1. Install Docker Desktop.
2. `cp .env.example .env` and change the password.
3. `docker compose up --build`
4. Open http://localhost:5000 (on a Mac, if port 5000 is busy, change "5000:5000" to "5050:5000").

## Deploy to the cloud (AWS EC2)
1. Launch an Ubuntu EC2 instance (check costs and free tier limits first).
2. In the security group, allow SSH from your IP only, and TCP 5000 for the site.
3. Install Docker and the Compose plugin, copy this folder, then repeat steps 2 and 3 above.
4. Terminate the instance when finished to avoid charges.

This is a demo: add rate limiting and HTTPS before any real use.
The checker uses simple keyword rules, so it can miss scams or flag safe messages.
# CyberSafe
