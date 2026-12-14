package com.port.logistics.web;

/** 1 cột hiển thị trong bảng danh sách. path có thể lồng nhau, vd "vessel.name". */
public record Col(String path, String label) {}
