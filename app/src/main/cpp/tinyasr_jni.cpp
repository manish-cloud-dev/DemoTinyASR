#include <jni.h>
#include <cstdint>
#include <string>
#include <vector>
#include "tinyasr.h"

namespace {
template <typename T>
T* fromHandle(jlong handle) {
    return reinterpret_cast<T*>(static_cast<uintptr_t>(handle));
}

jlong toHandle(void* ptr) {
    return static_cast<jlong>(reinterpret_cast<uintptr_t>(ptr));
}

std::string asString(JNIEnv* env, jstring value) {
    if (value == nullptr) return {};
    const char* chars = env->GetStringUTFChars(value, nullptr);
    if (chars == nullptr) return {};
    std::string result(chars);
    env->ReleaseStringUTFChars(value, chars);
    return result;
}

jobject resultObject(JNIEnv* env, jlong handle, const char* error) {
    jclass cls = env->FindClass(
        "com/example/bhashatranscript/data/TinyAsrEngine$NativeResult");
    if (cls == nullptr) return nullptr;
    jmethodID ctor = env->GetMethodID(cls, "<init>", "(JLjava/lang/String;)V");
    if (ctor == nullptr) return nullptr;
    jstring message = env->NewStringUTF(error == nullptr ? "" : error);
    if (message == nullptr) return nullptr;
    jobject result = env->NewObject(cls, ctor, handle, message);
    env->DeleteLocalRef(message);
    env->DeleteLocalRef(cls);
    return result;
}

jstring stringResult(JNIEnv* env, const char* value) {
    return env->NewStringUTF(value == nullptr ? "" : value);
}
} // namespace

extern "C" JNIEXPORT jobject JNICALL
Java_com_example_bhashatranscript_data_TinyAsrEngine_00024NativeApi_createModels(
    JNIEnv* env, jobject, jstring asrPath, jstring vadPath) {
    const std::string asr = asString(env, asrPath);
    const std::string vad = asString(env, vadPath);
    char error[512] = {};
    tinyasr_models* models =
        tinyasr_load_file(asr.c_str(), vad.c_str(), error, sizeof(error));
    return resultObject(env, toHandle(models), error);
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_bhashatranscript_data_TinyAsrEngine_00024NativeApi_modelLanguages(
    JNIEnv* env, jobject, jlong modelHandle) {
    tinyasr_models* models = fromHandle<tinyasr_models>(modelHandle);
    std::string languages;
    const uint32_t count = tinyasr_lang_count(models);
    for (uint32_t i = 0; i < count; ++i) {
        const char* language = tinyasr_lang(models, i);
        if (language == nullptr) continue;
        if (!languages.empty()) languages += ',';
        languages += language;
    }
    return stringResult(env, languages.c_str());
}

extern "C" JNIEXPORT jobject JNICALL
Java_com_example_bhashatranscript_data_TinyAsrEngine_00024NativeApi_createSession(
    JNIEnv* env, jobject, jlong modelHandle, jstring languageCode) {
    const std::string language = asString(env, languageCode);
    char error[512] = {};
    tinyasr_session* session = tinyasr_session_new(
        fromHandle<tinyasr_models>(modelHandle),
        language.c_str(), nullptr, 0, 0, error, sizeof(error));
    return resultObject(env, toHandle(session), error);
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_bhashatranscript_data_TinyAsrEngine_00024NativeApi_pushAudio(
    JNIEnv* env, jobject, jlong sessionHandle, jfloatArray samples) {
    if (samples == nullptr) return stringResult(env, "[]");
    const jsize length = env->GetArrayLength(samples);
    jfloat* data = env->GetFloatArrayElements(samples, nullptr);
    if (data == nullptr) return nullptr;
    const char* json = tinyasr_session_push(
        fromHandle<tinyasr_session>(sessionHandle),
        reinterpret_cast<const float*>(data), static_cast<size_t>(length));
    jstring result = stringResult(env, json);
    env->ReleaseFloatArrayElements(samples, data, JNI_ABORT);
    return result;
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_bhashatranscript_data_TinyAsrEngine_00024NativeApi_finishSession(
    JNIEnv* env, jobject, jlong sessionHandle) {
    return stringResult(env, tinyasr_session_finish(
        fromHandle<tinyasr_session>(sessionHandle)));
}

extern "C" JNIEXPORT void JNICALL
Java_com_example_bhashatranscript_data_TinyAsrEngine_00024NativeApi_freeSession(
    JNIEnv*, jobject, jlong sessionHandle) {
    tinyasr_session_free(fromHandle<tinyasr_session>(sessionHandle));
}

extern "C" JNIEXPORT void JNICALL
Java_com_example_bhashatranscript_data_TinyAsrEngine_00024NativeApi_freeModels(
    JNIEnv*, jobject, jlong modelHandle) {
    tinyasr_free(fromHandle<tinyasr_models>(modelHandle));
}
