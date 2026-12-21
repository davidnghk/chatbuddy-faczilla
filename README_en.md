# ChatBuddy by FacZilla

[![Build Status](https://github.com/davidnghk/chatbuddy-faczilla/actions/workflows/build.yml/badge.svg)](https://github.com/davidnghk/chatbuddy-faczilla/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Release](https://img.shields.io/github/v/release/davidnghk/chatbuddy-faczilla)](https://github.com/davidnghk/chatbuddy-faczilla/releases)

**ChatBuddy** is an independent AI voice assistant platform developed by FacZilla, built on the open-source [xiaozhi-esp32-server](https://github.com/xinnan-tech/xiaozhi-esp32-server) foundation.

## ✨ Key Features

- **🌐 Multilingual ASR**: Support for Cantonese, Mandarin, English, Filipino, Indonesian, and Vietnamese
- **🔄 Code-Switching**: Seamlessly handles mixed-language conversations
- **🈶 OpenCC Integration**: Automatic Simplified-to-Traditional Chinese conversion
- **⚡ Low-Latency IVRS**: Optimized for real-time voice response systems
- **🎙️ Custom Voice Profiles**: Cantonese (曉佳 HiuGaai), Mandarin, English, and Southeast Asian languages

## 🚀 Quick Start

### Prerequisites

- Docker and Docker Compose
- Python 3.8+ (for local development)
- Optional: ESP32 hardware for voice assistant deployment

### Installation

1. **Clone the repository**:
   ```bash
   git clone https://github.com/davidnghk/chatbuddy-faczilla.git
   cd chatbuddy-faczilla
   ```

2. **Using Docker Compose** (recommended):
   ```bash
   # Pull pre-built image from Docker Hub
   docker pull letsapp/chatbuddy-faczilla:latest
   
   # Or build locally
   cd chatbuddy-faczilla
   docker compose up -d
   ```

3. **Access the services**:
   - API Server: `http://localhost:8004`
   - Web Interface: `http://localhost:8002`
   - Admin Panel: `http://localhost:8003`

### Configuration

Edit `main/xiaozhi-server/config.yaml` to configure:

```yaml
# ASR Configuration
asr:
  provider: openai  # or your preferred ASR provider
  model_name: Qwen3-ASR-1.7B
  language: auto  # or specific: zh-HK, zh-CN, en, fil, id, vi
  base_url: http://your-asr-server:9001/v1/audio/transcriptions
  api_key: your-api-key
```

## 📚 Documentation

- [Deployment Guide](docs/deployment.md) - Complete deployment instructions
- [API Documentation](docs/api.md) - API endpoints and usage
- [Configuration Reference](docs/configuration.md) - All configuration options
- [FacZilla Changes](FACZILLA_CHANGES.md) - Custom modifications from upstream

## 🏗️ Architecture

```
┌─────────────────┐
│   ESP32 Device  │
└────────┬────────┘
         │ MQTT/WebSocket
         ▼
┌─────────────────┐
│  ChatBuddy API  │
│   (Port 8000)   │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  ASR/TTS/LLM    │
│   Providers     │
└─────────────────┘
```

## 🔧 Development

### Local Development Setup

```bash
# Create virtual environment
python3 -m venv venv
source venv/bin/activate

# Install dependencies
cd main/xiaozhi-server
pip install -r requirements.txt
pip install OpenCC

# Run server
python app.py
```

### Running Tests

```bash
cd main/xiaozhi-server
pytest tests/
```

## 📦 Deployment

See [docs/deployment.md](docs/deployment.md) for detailed deployment instructions including:
- Docker Compose deployment
- Kubernetes deployment
- Production considerations
- Monitoring and logging

## 🤝 Contributing

This is an independent product fork. For upstream contributions, please visit [xiaozhi-esp32-server](https://github.com/xinnan-tech/xiaozhi-esp32-server).

For FacZilla-specific features and bug reports, please use this repository's [Issue Tracker](https://github.com/davidnghk/chatbuddy-faczilla/issues).

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- **Original Project**: [xiaozhi-esp32-server](https://github.com/xinnan-tech/xiaozhi-esp32-server) by Professor Siyuan Liu's Team (South China University of Technology)
- **License**: MIT License
- **FacZilla Enhancements**: Multilingual ASR, OpenCC integration, language parameter support

## 📞 Support

- **Maintainer**: David Ng (david.ng.hk@gmail.com)
- **Organization**: FacZilla
- **Repository**: https://github.com/davidnghk/chatbuddy-faczilla
- **Issues**: https://github.com/davidnghk/chatbuddy-faczilla/issues

---

**Made with ❤️ by FacZilla**