#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"

NDK_DIR="${ANDROID_NDK_HOME:-${ANDROID_SDK_ROOT:-/opt/android/sdk}/ndk/28.2.13676358}"
SF_SRC_DIR="${STOCKFISH_SRC_DIR:-/tmp/Stockfish-sf_11/src}"
JNI_SRC="${SCRIPT_DIR}/stockfish/stockfish_jni.cpp"
OUT_BASE="${ROOT_DIR}/app/src/main/jniLibs"

if [ ! -d "${NDK_DIR}" ]; then
  echo "Android NDK not found at ${NDK_DIR}" >&2
  exit 1
fi

if [ ! -d "${SF_SRC_DIR}" ]; then
  echo "Downloading Stockfish sf_11 source into /tmp..."
  curl -fsSL https://codeload.github.com/official-stockfish/Stockfish/tar.gz/refs/tags/sf_11 -o /tmp/sf_11.tar.gz
  tar -xzf /tmp/sf_11.tar.gz -C /tmp
fi

TOOLCHAIN="${NDK_DIR}/toolchains/llvm/prebuilt/linux-x86_64/bin"
LLVM_STRIP="${TOOLCHAIN}/llvm-strip"

SF_SRCS=(
  "${SF_SRC_DIR}/benchmark.cpp"
  "${SF_SRC_DIR}/bitbase.cpp"
  "${SF_SRC_DIR}/bitboard.cpp"
  "${SF_SRC_DIR}/endgame.cpp"
  "${SF_SRC_DIR}/evaluate.cpp"
  "${SF_SRC_DIR}/material.cpp"
  "${SF_SRC_DIR}/misc.cpp"
  "${SF_SRC_DIR}/movegen.cpp"
  "${SF_SRC_DIR}/movepick.cpp"
  "${SF_SRC_DIR}/pawns.cpp"
  "${SF_SRC_DIR}/position.cpp"
  "${SF_SRC_DIR}/psqt.cpp"
  "${SF_SRC_DIR}/search.cpp"
  "${SF_SRC_DIR}/thread.cpp"
  "${SF_SRC_DIR}/timeman.cpp"
  "${SF_SRC_DIR}/tt.cpp"
  "${SF_SRC_DIR}/uci.cpp"
  "${SF_SRC_DIR}/ucioption.cpp"
  "${SF_SRC_DIR}/syzygy/tbprobe.cpp"
  "${JNI_SRC}"
)

COMMON_FLAGS=(
  -std=c++11
  -Os
  -flto
  -DNDEBUG
  -DIS_64BIT
  -fPIC
  -fno-exceptions
  -fno-rtti
  -fvisibility=hidden
  -fvisibility-inlines-hidden
  -ffunction-sections
  -fdata-sections
  -I"${SF_SRC_DIR}"
)

COMMON_LDFLAGS=(
  -shared
  -flto
  -static-libstdc++
  -Wl,--gc-sections
  -Wl,-z,max-page-size=16384
  -llog
  -latomic
)

build_abi() {
  local abi="$1"
  local compiler="$2"
  local extra_flags="$3"
  local out_dir="${OUT_BASE}/${abi}"
  mkdir -p "${out_dir}"
  local out_so="${out_dir}/libstockfish.so"

  echo "Building ${out_so}..."
  "${TOOLCHAIN}/${compiler}" \
    "${COMMON_FLAGS[@]}" \
    ${extra_flags} \
    "${SF_SRCS[@]}" \
    "${COMMON_LDFLAGS[@]}" \
    -o "${out_so}"

  "${LLVM_STRIP}" --strip-unneeded "${out_so}"
  ls -lh "${out_so}"
}

build_abi "arm64-v8a" "aarch64-linux-android24-clang++" "-DUSE_PREFETCH"
build_abi "x86_64" "x86_64-linux-android24-clang++" "-DUSE_PREFETCH -msse3 -mpopcnt -DUSE_POPCNT"
