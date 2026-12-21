# ChatBuddy Deployment Guide (English)

This guide covers deployment options for ChatBuddy by FacZilla.

## Table of Contents

- [Prerequisites](#prerequisites)
- [Docker Compose Deployment](#docker-compose-deployment)
- [Production Considerations](#production-considerations)
- [Monitoring and Logging](#monitoring-and-logging)
- [Troubleshooting](#troubleshooting)

## Prerequisites

### Required Software

- Docker 20.10+
- Docker Compose 2.0+
- 4GB RAM minimum (8GB recommended)
- 20GB disk space

### Optional Hardware

- ESP32 devices for voice assistant deployment
- GPU for local LLM inference (optional)

## Docker Compose Deployment

### 1. Clone Repository

```bash
git clone https://github.com/davidnghk/chatbuddy-faczilla.git
cd chatbuddy-faczilla
```

### 2. Configure Environment

Create `.env` file in the root directory:

```env
# Database
MYSQL_ROOT_PASSWORD=***
MYSQL_DATABASE=chatbuddy
MYSQL_USER=chatbuddy
MYSQL_PASSWORD=***

# API Keys (configure your providers)
OPENAI_API_KEY=***
QWEN_API_KEY=***

# Ports
API_PORT=8000
WEB_PORT=8002
ADMIN_PORT=8003
```

### 3. Start Services

```bash
cd main/xiaozhi-server
docker compose up -d
```

### 4. Verify Deployment

```bash
# Check container status
docker compose ps

# View logs
docker compose logs -f

# Test API endpoint
curl http://localhost:8000/health
```

### 5. Access Services

- **API Server**: http://localhost:8000
- **Web Interface**: http://localhost:8002
- **Admin Panel**: http://localhost:8003
- **Database**: localhost:3306

## Production Considerations

### Security

1. **Change Default Passwords**: Update all default credentials in `.env`
2. **Use HTTPS**: Configure reverse proxy (nginx/traefik) with SSL/TLS
3. **Network Isolation**: Use private networks for database and internal services
4. **Secrets Management**: Use Docker secrets or Kubernetes secrets

### Performance

1. **Resource Limits**: Set CPU/memory limits in docker-compose.yml
2. **Database Optimization**: Configure MySQL connection pooling
3. **Caching**: Enable Redis for session storage
4. **Load Balancing**: Use nginx or traefik for load balancing

### Scaling

1. **Horizontal Scaling**: Run multiple API instances behind load balancer
2. **Database Replication**: Set up MySQL master-slave replication
3. **Message Queue**: Use RabbitMQ/Kafka for async processing

## Monitoring and Logging

### Health Checks

```bash
# API health check
curl http://localhost:8000/health

# Database health check
mysqladmin ping -h localhost -u chatbuddy -p
```

### Logs

```bash
# View all logs
docker compose logs -f

# View specific service logs
docker compose logs -f chatbuddy-api

# View logs with timestamp
docker compose logs -f -t
```

### Metrics

Monitor the following metrics:

- **API Response Time**: Should be < 100ms for transcription
- **Error Rate**: Should be < 1%
- **CPU Usage**: Alert if > 80%
- **Memory Usage**: Alert if > 90%
- **Database Connections**: Alert if > 80% of max

## Troubleshooting

### Common Issues

1. **Container won't start**:
   ```bash
   docker compose logs chatbuddy-api
   ```

2. **Database connection failed**:
   ```bash
   docker compose exec mysql mysqladmin ping -u root -p
   ```

3. **API returning 500 errors**:
   ```bash
   docker compose logs chatbuddy-api | grep ERROR
   ```

### Getting Help

- Check [GitHub Issues](https://github.com/davidnghk/chatbuddy-faczilla/issues)
- Review [FACZILLA_CHANGES.md](../FACZILLA_CHANGES.md) for custom modifications
- Contact maintainer: david.ng.hk@gmail.com

## Update Procedure

### Updating ChatBuddy

```bash
# Pull latest changes
git pull origin main

# Rebuild and restart
cd main/xiaozhi-server
docker compose down
docker compose build
docker compose up -d

# Verify update
curl http://localhost:8000/health
```

### Rolling Back

```bash
# Check out previous version
git checkout <previous-tag>

# Rebuild and restart
cd main/xiaozhi-server
docker compose down
docker compose build
docker compose up -d
```

## Chinese Deployment Guide

For Chinese deployment instructions, see [deployment.md](deployment.md) (中文部署指南).

---

**Last Updated**: 2026-12-21