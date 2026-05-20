package com.autoservice.model;

public interface Exportable {
    String toCsvRow();
    String toReportLine();
}
