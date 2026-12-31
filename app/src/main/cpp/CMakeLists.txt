cmake_minimum_required(VERSION 3.22.1)
project(tinyasr_android LANGUAGES C CXX)

if(NOT ANDROID_ABI STREQUAL "arm64-v8a")
    message(FATAL_ERROR "TinyASR archive currently provided for arm64-v8a only")
endif()

set(TINYASR_DIR "${CMAKE_CURRENT_LIST_DIR}/prebuilt/arm64-v8a")
set(TINYASR_ARCHIVE "${TINYASR_DIR}/libtinyasr.a")

if(NOT EXISTS "${TINYASR_ARCHIVE}")
    message(FATAL_ERROR "Missing ${TINYASR_ARCHIVE}; copy it from the GitHub artifact")
endif()

add_library(tinyasr STATIC IMPORTED)
set_target_properties(tinyasr PROPERTIES
    IMPORTED_LOCATION "${TINYASR_ARCHIVE}"
    INTERFACE_INCLUDE_DIRECTORIES "${TINYASR_DIR}"
)

add_library(tinyasr_jni SHARED tinyasr_jni.cpp)
target_compile_features(tinyasr_jni PRIVATE cxx_std_17)

find_library(android-log log)
target_link_libraries(tinyasr_jni PRIVATE tinyasr "${android-log}")
