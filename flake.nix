{
  description = "GameWiki development environment";

  inputs.nixpkgs.url = "github:NixOS/nixpkgs/nixpkgs-unstable";

  outputs = { self, nixpkgs }:
    let
      systems = [ "x86_64-linux" "aarch64-linux" ];
      forAllSystems = f:
        nixpkgs.lib.genAttrs systems (system: f nixpkgs.legacyPackages.${system});
    in
    {
      devShells = forAllSystems (pkgs:
        let
          d1Watch = pkgs.writeShellApplication {
            name = "d1-watch";
            runtimeInputs = [
              pkgs.coreutils
              pkgs.docker
              pkgs.docker-compose
            ];
            text = ''
              root="$1"
              cd /
              while true; do
                users=()
                for p in /proc/[0-9]*; do
                  pid=$(basename "$p")
                  [ "$pid" = "$$" ] && continue
                  cwd=$(readlink "$p/cwd" 2>/dev/null) || continue
                  case "$cwd" in
                    "$root" | "$root"/*) users+=("$pid") ;;
                  esac
                done
                if [ "''${#users[@]}" -eq 0 ]; then
                  docker-compose -f "$root/packages/docker/compose.yaml" stop
                  docker-compose -f "$root/tools/cloudflared/compose.yaml" stop
                  if [ -f "$root/.direnv/dockerd.pid" ]; then
                    kill "$(cat "$root/.direnv/dockerd.pid")" 2>/dev/null || true
                    rm -f "$root/.direnv/dockerd.pid"
                  fi
                  break
                fi
                for pid in "''${users[@]}"; do
                  tail --pid="$pid" -f /dev/null
                done
              done
              rm -f "$root/.direnv/d1-watch.pid"
            '';
          };
          dockerdStart = pkgs.writeShellApplication {
            name = "dockerd-start";
            runtimeInputs = [
              pkgs.coreutils
              pkgs.docker
              pkgs.rootlesskit
              pkgs.slirp4netns
              pkgs.iptables
              pkgs.inotify-tools
            ];
            text = ''
              pidfile="$1"
              runtime="''${XDG_RUNTIME_DIR:-/run/user/$(id -u)}"
              export PATH="$PATH:/run/wrappers/bin"
              setsid nohup dockerd-rootless >"$runtime/dockerd-rootless.log" 2>&1 &
              echo $! >"$pidfile"
              while [ ! -S "$runtime/docker.sock" ]; do
                inotifywait -qq -e create "$runtime"
              done
            '';
          };
          containersUp = pkgs.writeShellApplication {
            name = "containers-up";
            runtimeInputs = [
              pkgs.coreutils
              pkgs.docker
              pkgs.docker-compose
            ];
            text = ''
              root="$1"
              export GAMEWIKI_DOCKER_DIR="$root/.docker"
              mkdir -p "$root/.direnv" "$GAMEWIKI_DOCKER_DIR/d1" "$GAMEWIKI_DOCKER_DIR/r2"
              if ! docker info >/dev/null 2>&1; then
                ${dockerdStart}/bin/dockerd-start "$root/.direnv/dockerd.pid"
              fi
              if [ -f "$root/.env.development.local" ]; then
                docker-compose --env-file "$root/.env.development.local" -f "$root/packages/docker/compose.yaml" up -d
                docker-compose --env-file "$root/.env.development.local" -f "$root/tools/cloudflared/compose.yaml" up -d
              else
                docker-compose -f "$root/packages/docker/compose.yaml" up -d
              fi
              if ! { [ -f "$root/.direnv/d1-watch.pid" ] && kill -0 "$(cat "$root/.direnv/d1-watch.pid")" 2>/dev/null; }; then
                (cd / && setsid nohup ${d1Watch}/bin/d1-watch "$root" >/dev/null 2>&1 & echo $! >"$root/.direnv/d1-watch.pid")
              fi
            '';
          };
        in
        {
          default = pkgs.mkShell {
            packages = [
              pkgs.bun
              pkgs.nodejs
              pkgs.pnpm
              pkgs.docker
              pkgs.docker-compose
              containersUp
            ];
            shellHook = ''
              export DOCKER_HOST="''${DOCKER_HOST:-unix://''${XDG_RUNTIME_DIR:-/run/user/$(id -u)}/docker.sock}"
            '';
          };
        });
    };
}
