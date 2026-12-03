package com.example.kostlab;

/** Data satu kartu di list. Semua field opsional kecuali title. */
public class Row {
    public String title, sub, body, meta, badge, lead;
    /** indeks data sumber; diisi otomatis oleh ListFilter supaya klik tetap benar setelah difilter */
    public int ref = -1;
    public Row(String title) { this.title = title; }
    public Row sub(String s) { sub = s; return this; }
    public Row body(String s) { body = s; return this; }
    public Row meta(String s) { meta = s; return this; }
    public Row badge(String s) { badge = s; return this; }
    /** teks pendek di avatar bulat sebelah kiri (nomor kamar atau inisial) */
    public Row lead(String s) { lead = s; return this; }
}
