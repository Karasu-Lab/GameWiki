#!/usr/bin/env bash
set -u

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
name="gamewiki-d1"
image="gamewiki-d1"
volume="gamewiki-d1-state"
port="8787"
state_dir="$root/.direnv"
pid_file="$state_dir/d1-watch.pid"
grace_checks=3
interval=10

export DOCKER_HOST="${DOCKER_HOST:-unix://${XDG_RUNTIME_DIR:-/run/user/$(id -u)}/docker.sock}"

is_running() {
  [ "$(docker inspect -f '{{.State.Running}}' "$name" 2>/dev/null)" = "true" ]
}

workspace_users() {
  local count=0 cwd p
  for p in /proc/[0-9]*; do
    [ "${p#/proc/}" = "$$" ] && continue
    cwd="$(readlink "$p/cwd" 2>/dev/null)" || continue
    case "$cwd" in
      "$root" | "$root"/*) count=$((count + 1)) ;;
    esac
  done
  echo "$count"
}

up() {
  if ! docker info >/dev/null 2>&1; then
    echo "d1: rootless Docker daemon is not reachable at $DOCKER_HOST" >&2
    return 0
  fi

  if ! is_running; then
    docker build -q -t "$image" "$root/docker/d1" >/dev/null || return 0
    docker run -d --rm \
      --name "$name" \
      -p "127.0.0.1:$port:8787" \
      -v "$volume:/data" \
      "$image" >/dev/null || return 0
  fi

  mkdir -p "$state_dir"
  if [ -f "$pid_file" ] && kill -0 "$(cat "$pid_file")" 2>/dev/null; then
    return 0
  fi
  (
    cd /
    setsid nohup bash "$root/scripts/d1.sh" watch >/dev/null 2>&1 &
    echo $! >"$pid_file"
  )
}

watch() {
  cd /
  local idle=0
  while is_running; do
    if [ "$(workspace_users)" -eq 0 ]; then
      idle=$((idle + 1))
    else
      idle=0
    fi
    if [ "$idle" -ge "$grace_checks" ]; then
      docker stop "$name" >/dev/null 2>&1
      break
    fi
    sleep "$interval"
  done
  rm -f "$pid_file"
}

stop() {
  docker stop "$name" >/dev/null 2>&1
}

case "${1:-}" in
  up) up ;;
  watch) watch ;;
  stop) stop ;;
  *) echo "usage: d1.sh up|watch|stop" >&2; exit 1 ;;
esac
