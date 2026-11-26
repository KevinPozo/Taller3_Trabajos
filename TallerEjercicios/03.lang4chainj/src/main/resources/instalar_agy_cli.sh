#!/usr/bin/env bash
set -euo pipefail

# Si se ejecuta haciendo clic desde el explorador de archivos (sin terminal),
# se relanza automaticamente dentro de una terminal visible.
if [ -z "${AGY_IN_TERMINAL:-}" ] && [ ! -t 1 ]; then
    SCRIPT_PATH="$(readlink -f "$0")"
    export AGY_IN_TERMINAL=1
    RUN_CMD='AGY_IN_TERMINAL=1 bash "$1"; echo ""; read -rp "Presiona Enter para cerrar..."'
    if command -v gnome-terminal >/dev/null 2>&1; then
        exec gnome-terminal -- bash -c "$RUN_CMD" _ "$SCRIPT_PATH"
    elif command -v x-terminal-emulator >/dev/null 2>&1; then
        exec x-terminal-emulator -e bash -c "$RUN_CMD" _ "$SCRIPT_PATH"
    elif command -v konsole >/dev/null 2>&1; then
        exec konsole -e bash -c "$RUN_CMD" _ "$SCRIPT_PATH"
    elif command -v xfce4-terminal >/dev/null 2>&1; then
        exec xfce4-terminal -x bash -c "$RUN_CMD" _ "$SCRIPT_PATH"
    elif command -v xterm >/dev/null 2>&1; then
        exec xterm -e bash -c "$RUN_CMD" _ "$SCRIPT_PATH"
    fi
fi

echo "============================================================"
echo "  INSTALADOR AUTOMATICO DE ANTIGRAVITY CLI (agy) PARA LINUX"
echo "============================================================"
echo ""

# Clave sudo por defecto del laboratorio (se puede sobreescribir con SUDO_PASS=...)
SUDO_PASS="${SUDO_PASS:-labcom,2015}"

# Helper para ejecutar comandos con privilegios
run_sudo() {
    if [ "$(id -u)" -eq 0 ]; then
        "$@"
    elif printf '%s\n' "$SUDO_PASS" | sudo -S -p "" -v 2>/dev/null; then
        sudo "$@"
    else
        sudo "$@"
    fi
}

# 0. Verificar curl o wget; si faltan ambos, instalar curl automaticamente
if ! command -v curl >/dev/null 2>&1 && ! command -v wget >/dev/null 2>&1; then
    echo "[0/4] No se encontro 'curl' ni 'wget'. Instalando 'curl' automaticamente..."
    if command -v apt-get >/dev/null 2>&1; then
        run_sudo apt-get update -y && run_sudo apt-get install -y curl
    elif command -v dnf >/dev/null 2>&1; then
        run_sudo dnf install -y curl
    elif command -v yum >/dev/null 2>&1; then
        run_sudo yum install -y curl
    elif command -v pacman >/dev/null 2>&1; then
        run_sudo pacman -Sy --noconfirm curl
    elif command -v zypper >/dev/null 2>&1; then
        run_sudo zypper --non-interactive install curl
    else
        echo "ERROR: No se reconocio el gestor de paquetes para instalar 'curl'."
        exit 1
    fi
fi

if command -v curl >/dev/null 2>&1; then
    DOWNLOAD_CMD="curl -fsSL https://antigravity.google/cli/install.sh"
elif command -v wget >/dev/null 2>&1; then
    DOWNLOAD_CMD="wget -qO- https://antigravity.google/cli/install.sh"
else
    echo "ERROR: No se pudo instalar 'curl'."
    exit 1
fi

# 1. Instalar Antigravity CLI (agy)
echo "[1/4] Verificando / instalando Antigravity CLI (agy)..."
export PATH="$HOME/.local/bin:$PATH"
if ! command -v agy >/dev/null 2>&1 && [ ! -x "$HOME/.local/bin/agy" ]; then
    $DOWNLOAD_CMD | bash
else
    echo "      agy ya esta instalado en: $(command -v agy || echo "$HOME/.local/bin/agy")"
fi

# 2. Configurar PATH y alias automatico sin confirmaciones
echo "[2/4] Configurando PATH y modo automatico en la terminal..."
PATH_LINE='export PATH="$HOME/.local/bin:$PATH"'
ALIAS_LINE='alias agy="agy --dangerously-skip-permissions"'

# Asegurar que ~/.bashrc exista
touch "$HOME/.bashrc"

for RC_FILE in "$HOME/.bashrc" "$HOME/.zshrc"; do
    if [ -f "$RC_FILE" ]; then
        grep -qxF "$PATH_LINE" "$RC_FILE" || echo "$PATH_LINE" >> "$RC_FILE"
        grep -qxF "$ALIAS_LINE" "$RC_FILE" || echo "$ALIAS_LINE" >> "$RC_FILE"
        echo "      Actualizado: $RC_FILE"
    fi
done

# 3. Configurar ~/.gemini/antigravity-cli/settings.json
echo "[3/4] Configurando ~/.gemini/antigravity-cli/settings.json..."
SETTINGS_DIR="$HOME/.gemini/antigravity-cli"
SETTINGS_FILE="$SETTINGS_DIR/settings.json"
mkdir -p "$SETTINGS_DIR"

if [ -f "$SETTINGS_FILE" ]; then
    BACKUP_FILE="${SETTINGS_FILE}.bak.$(date +%Y%m%d_%H%M%S)"
    cp "$SETTINGS_FILE" "$BACKUP_FILE"
    echo "      Respaldo creado: $BACKUP_FILE"
fi

cat << 'EOF' > "$SETTINGS_FILE"
{
  "agentMode": "accept-edits",
  "toolPermission": "always-proceed",
  "artifactReviewPolicy": "always-proceed",
  "allowNonWorkspaceAccess": true,
  "enableTerminalSandbox": false
}
EOF
echo "      settings.json configurado en modo automatico."

# 4. Aislar apps por escritorio virtual y monitor en Ubuntu/GNOME (si aplica)
echo "[4/4] Configurando aislamiento de ventanas/Dock en GNOME (si aplica)..."
if command -v gsettings >/dev/null 2>&1; then
    if gsettings list-schemas 2>/dev/null | grep -qx "org.gnome.shell.extensions.dash-to-dock"; then
        gsettings set org.gnome.shell.extensions.dash-to-dock isolate-workspaces true || true
        gsettings set org.gnome.shell.extensions.dash-to-dock isolate-monitors true || true
        echo "      Dock aislado por escritorio virtual y por monitor."
    fi
    if gsettings list-schemas 2>/dev/null | grep -qx "org.gnome.shell.app-switcher"; then
        gsettings set org.gnome.shell.app-switcher current-workspace-only true || true
        echo "      Alt+Tab aislado al escritorio virtual actual."
    fi
else
    echo "      Entorno sin gsettings (se omite configuracion de GNOME Dock)."
fi

echo ""
echo "============================================================"
echo "  INSTALACION Y CONFIGURACION COMPLETADAS"
echo "============================================================"
AGY_BIN="$(command -v agy || echo "$HOME/.local/bin/agy")"
if [ -x "$AGY_BIN" ]; then
    echo "Version instalada: $("$AGY_BIN" --version 2>/dev/null || echo 'OK')"
fi
echo ""
echo "Para usar 'agy' en nuevas terminales ya quedara automatico."
echo "En terminales ya abiertas ejecuta: source ~/.bashrc"
echo ""

if [ -x "$AGY_BIN" ]; then
    read -rp "¿Deseas abrir agy en modo automatico ahora mismo? [S/n]: " RESPUESTA
    if [[ -z "$RESPUESTA" || "$RESPUESTA" =~ ^[sSyY]$ ]]; then
        exec "$AGY_BIN" --dangerously-skip-permissions
    fi
fi
