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
                  break
                fi
                for pid in "''${users[@]}"; do
                  tail --pid="$pid" -f /dev/null
                done
              done
              rm -f "$root/.direnv/d1-watch.pid"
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
            ];
            shellHook = ''
              export DOCKER_HOST="''${DOCKER_HOST:-unix://''${XDG_RUNTIME_DIR:-/run/user/$(id -u)}/docker.sock}"
              if docker info >/dev/null 2>&1; then
                root="$PWD"
                docker-compose -f "$root/packages/docker/compose.yaml" up -d --no-build
                mkdir -p "$root/.direnv"
                if ! { [ -f "$root/.direnv/d1-watch.pid" ] && kill -0 "$(cat "$root/.direnv/d1-watch.pid")" 2>/dev/null; }; then
                  (cd / && setsid nohup ${d1Watch}/bin/d1-watch "$root" >/dev/null 2>&1 & echo $! >"$root/.direnv/d1-watch.pid")
                fi
              fi
            '';
          };
        });
    };
}
