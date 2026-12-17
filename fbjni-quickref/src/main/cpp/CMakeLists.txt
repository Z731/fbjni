cmake_minimum_required(VERSION 3.22.1)
project(fbjni_quickref LANGUAGES CXX)

find_package(fbjni REQUIRED CONFIG)

add_library(doc_tests SHARED ../../../../test/jni/doc_tests.cpp)
target_compile_features(doc_tests PRIVATE cxx_std_20)
target_compile_options(doc_tests PRIVATE -UNDEBUG)
target_link_libraries(doc_tests fbjni::fbjni)

add_library(quickref_extras SHARED quickref_extras.cpp)
target_compile_features(quickref_extras PRIVATE cxx_std_20)
target_link_libraries(quickref_extras fbjni::fbjni)
