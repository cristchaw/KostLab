package com.example.kostlab;

/** Data satu kartu di list. Semua field opsional kecuali title. */
public class Row {
    public String title, sub, body, meta, badge;
    public Row(String title) { this.title = title; }
    public Row sub(String s) { sub = s; return this; }
    public Row body(String s) { body = s; return this; }
    public Row meta(String s) { meta = s; return this; }
    public Row badge(String s) { badge = s; return this; }
}
