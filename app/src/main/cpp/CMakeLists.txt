cmake_minimum_required(VERSION 3.22.1)
project(pty)
add_library(pty SHARED pty.cpp)
target_compile_options(pty PRIVATE -O2 -s)