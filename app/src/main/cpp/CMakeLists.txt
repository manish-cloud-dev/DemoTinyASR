cmake_minimum_required(VERSION 3.22.1)
project(tinyasr_android LANGUAGES C CXX)

if(NOT ANDROID_ABI STREQUAL "arm64-v8a")
    message(FATAL_ERROR "TinyASR archive is currently available only for arm64-v8a")
endif()

set(TINYASR_DIR "${CMAKE_CURRENT_LIST_DIR}/prebuilt/arm64-v8a")
set(TINYASR_ARCHIVE "${TINYASR_DIR}/libtinyasr.a")

if(NOT EXISTS "${TINYASR_ARCHIVE}")
    message(FATAL_ERROR "Missing TinyASR archive: ${TINYASR_ARCHIVE}")
endif()
if(NOT EXISTS "${TINYASR_DIR}/tinyasr.h")
    message(FATAL_ERROR "Missing tinyasr.h in ${TINYASR_DIR}")
endif()
if(NOT EXISTS "${CMAKE_CURRENT_LIST_DIR}/tinyasr_jni.cpp")
    message(FATAL_ERROR "Missing tinyasr_jni.cpp")
endif()

add_library(tinyasr STATIC IMPORTED)
set_target_properties(tinyasr PROPERTIES
    IMPORTED_LOCATION "${TINYASR_ARCHIVE}"
    INTERFACE_INCLUDE_DIRECTORIES "${TINYASR_DIR}"
)

add_library(tinyasr_jni SHARED tinyasr_jni.cpp)
target_compile_features(tinyasr_jni PRIVATE cxx_std_17)

find_library(android-lib android REQUIRED)
find_library(log-lib log REQUIRED)
find_library(dl-lib dl REQUIRED)
find_library(m-lib m REQUIRED)

target_link_libraries(tinyasr_jni PRIVATE
    tinyasr
    "${android-lib}"
    "${log-lib}"
    "${dl-lib}"
    "${m-lib}"
)
