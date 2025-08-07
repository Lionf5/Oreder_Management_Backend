# Docker Setup Guide for Order Management System

## Prerequisites

Before installing Docker Desktop, ensure your system meets these requirements:

- **Windows 10/11 64-bit**: Pro, Enterprise, or Education (Build 16299 or later)
- **WSL 2**: Windows Subsystem for Linux 2 (recommended)
- **Virtualization**: Enabled in BIOS/UEFI
- **RAM**: At least 4GB (8GB recommended)

## Step 1: Install Docker Desktop

1. **Download Docker Desktop**:
   - Visit: https://www.docker.com/products/docker-desktop/
   - Click "Download for Windows"
   - Choose the appropriate version for your system

2. **Run the Installer**:
   - Double-click the downloaded `.exe` file
   - Follow the installation wizard
   - **Important**: Check "Use WSL 2 instead of Hyper-V" if you have WSL 2 installed
   - Complete the installation

3. **Restart Your Computer**:
   - After installation, restart your computer to ensure all components are properly initialized

## Step 2: Start Docker Desktop

1. **Launch Docker Desktop**:
   - Search for "Docker Desktop" in the Start menu
   - Click to start the application
   - Wait for the Docker icon to appear in the system tray (bottom-right corner)

2. **First Run Setup**:
   - Docker Desktop may ask for permission to install additional components
   - Accept all prompts
   - Wait for the initial setup to complete

## Step 3: Verify Installation

Run the verification script:
```bash
verify-docker.bat
```

Or manually check:
```bash
docker --version
docker-compose --version
docker info
```

## Step 4: Run the Order Management System

Once Docker is properly installed and running:

1. **Start the application**:
   ```bash
   docker-compose up -d --build
   ```

2. **Check service status**:
   ```bash
   docker-compose ps
   ```

3. **View logs**:
   ```bash
   docker-compose logs -f
   ```

## Troubleshooting

### Common Issues:

1. **"Docker is not recognized"**:
   - Ensure Docker Desktop is installed and running
   - Restart your terminal/PowerShell
   - Check if Docker Desktop is in the system tray

2. **"Docker daemon is not running"**:
   - Start Docker Desktop from the Start menu
   - Wait for the Docker icon to appear in the system tray
   - Check Docker Desktop status in the system tray

3. **WSL 2 Issues**:
   - Enable WSL 2: `wsl --set-default-version 2`
   - Update WSL: `wsl --update`

4. **Virtualization Issues**:
   - Enable virtualization in BIOS/UEFI settings
   - Enable Hyper-V or WSL 2 in Windows features

5. **Permission Issues**:
   - Run PowerShell as Administrator
   - Ensure your user account has appropriate permissions

### System Requirements Check:

```powershell
# Check Windows version
winver

# Check if virtualization is enabled
systeminfo | findstr "Virtualization"

# Check WSL version
wsl --version
```

## Alternative: Using Docker without Docker Desktop

If you prefer not to use Docker Desktop, you can install Docker Engine directly:

1. **Install WSL 2**:
   ```powershell
   wsl --install
   ```

2. **Install Docker Engine in WSL 2**:
   - Follow the official Docker Engine installation guide for Ubuntu
   - Available at: https://docs.docker.com/engine/install/ubuntu/

3. **Install Docker Compose**:
   ```bash
   sudo apt-get update
   sudo apt-get install docker-compose-plugin
   ```

## Next Steps

After Docker is properly installed:

1. Run the verification script: `verify-docker.bat`
2. Start the application: `docker-compose up -d --build`
3. Test the APIs: `test-api.bat`
4. Access the services:
   - Order Service: http://localhost:8081
   - Payment Service: http://localhost:8082
   - Notification Service: http://localhost:8083
   - Kafka UI: http://localhost:8080

## Support

If you encounter issues:

1. Check Docker Desktop logs
2. Restart Docker Desktop
3. Restart your computer
4. Reinstall Docker Desktop if necessary

For more help, visit: https://docs.docker.com/desktop/windows/ 