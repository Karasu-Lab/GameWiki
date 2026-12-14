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
            runtimeInputs = [ pkgs.docker pkgs.docker-compose ];
            text = ''
              root="$1"
              idle=0
              cd /
              while [ "$(docker inspect -f '{{.State.Running}}' gamewiki-d1 2>/dev/null)" = true ]; do
                users=0
                for p in /proc/[0-9]*; do
                  [ "$p" = "/proc/$$" ] && continue
                  cwd=$(readlink "$p/cwd" 2>/dev/null) || continue
                  case "$cwd" in
                    "$root" | "$root"/*) users=$((users + 1)) ;;
                  esac
                done
                if [ "$users" -eq 0 ]; then idle=$((idle + 1)); else idle=0; fi
                if [ "$idle" -ge 3 ]; then
                  docker-compose -f "$root/packages/docker/compose.yaml" stop
                  break
                fi
                sleep 10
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
                docker-compose -f "$root/packages/docker/compose.yaml" up -d --build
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
