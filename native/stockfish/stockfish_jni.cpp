#include <jni.h>

#include <algorithm>
#include <atomic>
#include <cstdint>
#include <iostream>
#include <memory>
#include <mutex>
#include <sstream>
#include <string>

#include "bitboard.h"
#include "endgame.h"
#include "position.h"
#include "search.h"
#include "thread.h"
#include "tt.h"
#include "uci.h"

namespace PSQT {
void init();
}

namespace {

std::mutex g_engine_mutex;
bool g_initialized = false;
int g_current_hash_mb = -1;
std::atomic<int64_t> g_active_token{0};
std::atomic<int64_t> g_cancelled_token{0};

struct CoutRedirectGuard {
  std::streambuf* old_buf;
  explicit CoutRedirectGuard(std::streambuf* new_buf) : old_buf(std::cout.rdbuf(new_buf)) {}
  ~CoutRedirectGuard() {
    std::cout.flush();
    std::cout.rdbuf(old_buf);
  }
  CoutRedirectGuard(const CoutRedirectGuard&) = delete;
  CoutRedirectGuard& operator=(const CoutRedirectGuard&) = delete;
};

bool ensureInitializedLocked(int hashMb, int threads) {
  const int safeHash = std::max(1, std::min(hashMb, 32));
  const int safeThreads = std::max(1, std::min(threads, 2));
  if (!g_initialized) {
    UCI::init(Options);
    PSQT::init();
    Bitboards::init();
    Position::init();
    Bitbases::init();
    Endgames::init();
    Options["Threads"] = std::to_string(safeThreads);
    Options["Hash"] = std::to_string(safeHash);
    Threads.set(static_cast<size_t>(safeThreads));
    Search::clear();
    g_current_hash_mb = safeHash;
    g_initialized = true;
  } else if (g_current_hash_mb != safeHash) {
    Options["Hash"] = std::to_string(safeHash);
    g_current_hash_mb = safeHash;
  }
  return true;
}

}  // namespace

extern "C" {

JNIEXPORT jboolean JNICALL
Java_com_sjos_learnxadrez_data_engine_StockfishNativeBridge_nativeInit(
    JNIEnv*,
    jclass,
    jint hashMb,
    jint threads) {
  std::lock_guard<std::mutex> lock(g_engine_mutex);
  return ensureInitializedLocked(static_cast<int>(hashMb), static_cast<int>(threads))
      ? JNI_TRUE
      : JNI_FALSE;
}

JNIEXPORT jstring JNICALL
Java_com_sjos_learnxadrez_data_engine_StockfishNativeBridge_nativeAnalyze(
    JNIEnv* env,
    jclass,
    jstring fenJstr,
    jint depth,
    jint movetimeMs,
    jint hashMb,
    jlong requestToken) {
  if (fenJstr == nullptr) {
    return env->NewStringUTF("ERROR:EMPTY_FEN");
  }

  const char* fenChars = env->GetStringUTFChars(fenJstr, nullptr);
  if (fenChars == nullptr) {
    return env->NewStringUTF("ERROR:OOM");
  }
  std::string fen(fenChars);
  env->ReleaseStringUTFChars(fenJstr, fenChars);

  const int64_t token = static_cast<int64_t>(requestToken);
  if (g_cancelled_token.load(std::memory_order_acquire) >= token) {
    return env->NewStringUTF("CANCELLED");
  }

  std::lock_guard<std::mutex> lock(g_engine_mutex);
  if (g_cancelled_token.load(std::memory_order_acquire) >= token) {
    return env->NewStringUTF("CANCELLED");
  }

  ensureInitializedLocked(static_cast<int>(hashMb), 1);

  std::ostringstream captured;
  {
    CoutRedirectGuard redirectGuard(captured.rdbuf());

    Position pos;
    StateListPtr states(new std::deque<StateInfo>(1));
    pos.set(fen, false, &states->back(), Threads.main());
    if (!pos.pos_is_ok()) {
      return env->NewStringUTF("ERROR:INVALID_FEN");
    }

    Search::LimitsType limits;
    limits.startTime = now();
    if (depth > 0) {
      limits.depth = std::min(static_cast<int>(depth), 20);
    }
    if (movetimeMs > 0) {
      limits.movetime = std::min(static_cast<int>(movetimeMs), 10000);
    }

    g_active_token.store(token, std::memory_order_release);
    if (g_cancelled_token.load(std::memory_order_acquire) >= token) {
      g_active_token.store(0, std::memory_order_release);
      return env->NewStringUTF("CANCELLED");
    }

    Threads.start_thinking(pos, states, limits, false);
    Threads.main()->wait_for_search_finished();
    g_active_token.store(0, std::memory_order_release);
  }

  if (g_cancelled_token.load(std::memory_order_acquire) >= token) {
    return env->NewStringUTF("CANCELLED");
  }

  return env->NewStringUTF(captured.str().c_str());
}

JNIEXPORT void JNICALL
Java_com_sjos_learnxadrez_data_engine_StockfishNativeBridge_nativeStop(
    JNIEnv*,
    jclass,
    jlong requestToken) {
  const int64_t token = static_cast<int64_t>(requestToken);
  int64_t prev = g_cancelled_token.load(std::memory_order_acquire);
  while (prev < token &&
         !g_cancelled_token.compare_exchange_weak(
             prev, token, std::memory_order_acq_rel, std::memory_order_acquire)) {
  }
  if (g_initialized) {
    const int64_t active = g_active_token.load(std::memory_order_acquire);
    if (active == 0 || active <= token) {
      Threads.stop = true;
    }
  }
}

JNIEXPORT void JNICALL
Java_com_sjos_learnxadrez_data_engine_StockfishNativeBridge_nativeClearMemory(
    JNIEnv*,
    jclass,
    jint idleHashMb) {
  std::lock_guard<std::mutex> lock(g_engine_mutex);
  if (!g_initialized) return;
  Threads.stop = true;
  Threads.main()->wait_for_search_finished();
  Search::clear();
  const int safeIdleHash = std::max(1, std::min(static_cast<int>(idleHashMb), 8));
  if (g_current_hash_mb != safeIdleHash) {
    Options["Hash"] = std::to_string(safeIdleHash);
    g_current_hash_mb = safeIdleHash;
  }
}

}  // extern "C"
