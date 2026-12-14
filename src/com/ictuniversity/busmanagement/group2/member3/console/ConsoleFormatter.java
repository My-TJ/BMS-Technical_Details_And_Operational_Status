package com.ictuniversity.busmanagement.group2.console;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Formats domain records, tables, and dashboards for console presentation. */
public class ConsoleFormatter {
    private static final int CARD_WIDTH = 70;
    private static final int LABEL_WIDTH = 19;
    private static final int VALUE_WIDTH = CARD_WIDTH - LABEL_WIDTH - 5; // " " + label + " : " + value + " "

    public static void printBus(Bus bus) {
        if (bus == null) {
            return;
        }
        String borderTop = ConsoleTheme.topLeft() + ConsoleTheme.repeat(ConsoleTheme.horiz(), CARD_WIDTH)
                + ConsoleTheme.topRight();
        String borderBottom = ConsoleTheme.botLeft() + ConsoleTheme.repeat(ConsoleTheme.horiz(), CARD_WIDTH)
                + ConsoleTheme.botRight();

        System.out.println();
        System.out.println(ConsoleTheme.border(borderTop));

        // Card header: Bus ID on left, colored status badge on right
        String busIdText = safe(bus.getBusId());
        String statusPlain = ConsoleTheme.statusPlainText(bus.getOperationalStatus());
        int spaceBetween = Math.max(1, CARD_WIDTH - 2 - busIdText.length() - statusPlain.length());
        System.out.println(
                ConsoleTheme.border(ConsoleTheme.vert())
                + " "
                + ConsoleTheme.title(busIdText)
                + ConsoleTheme.repeat(" ", spaceBetween)
                + ConsoleTheme.formatStatus(bus.getOperationalStatus())
                + " "
                + ConsoleTheme.border(ConsoleTheme.vert()));

        printCardDivider("Technical Specifications");
        printCardFieldIfAvailable("Make", bus.getMake());
        printCardFieldIfAvailable("Model", bus.getModel());
        printCardFieldIfAvailable("Year", bus.getYear());
        printCardField("Fuel Type", bus.getFuelType());
        printCardField("Engine Details", bus.getEngineDetails());
        printCardField("Engine Power", bus.getEnginePower());
        printCardFieldIfAvailable("Engine Torque", bus.getEngineTorque());
        printCardFieldIfAvailable("Transmission", bus.getTransmission());
        printCardFieldIfAvailable("Fuel Tank Capacity", bus.getFuelTankCapacity());
        printCardField("Fuel Consumption", bus.getFuelConsumption());
        printCardFieldIfAvailable("Seating Capacity", bus.getSeatingCapacity());

        printCardDivider("Verification & Status");
        printCardField("Information Source", bus.getInformationSource());
        printCardField("Verification Date", bus.getVerificationDate());
        printCardStatusField("Operational Status", bus.getOperationalStatus());
        if (bus.getOperationalStatus() != null
                && !"In Service".equals(bus.getOperationalStatus())) {
            printCardHighlightedField("Reason", bus.getReasonForUnavailability(), ConsoleTheme.BRIGHT_YELLOW);
        }

        System.out.println(ConsoleTheme.border(borderBottom));
    }

    public static void printMaintenanceRecord(MaintenanceRecord record) {
        if (record == null) {
            return;
        }
        String borderTop = ConsoleTheme.topLeft() + ConsoleTheme.repeat(ConsoleTheme.horiz(), CARD_WIDTH)
                + ConsoleTheme.topRight();
        String borderBottom = ConsoleTheme.botLeft() + ConsoleTheme.repeat(ConsoleTheme.horiz(), CARD_WIDTH)
                + ConsoleTheme.botRight();

        System.out.println();
        System.out.println(ConsoleTheme.border(borderTop));

        String leftTitle = "BUS: " + safe(record.getBusId());
        String rightDate = "Date: " + safe(record.getMaintenanceDate());
        int spaceBetween = Math.max(1, CARD_WIDTH - 2 - leftTitle.length() - rightDate.length());
        System.out.println(
                ConsoleTheme.border(ConsoleTheme.vert())
                + " "
                + ConsoleTheme.title(leftTitle)
                + ConsoleTheme.repeat(" ", spaceBetween)
                + ConsoleTheme.accent(rightDate)
                + " "
                + ConsoleTheme.border(ConsoleTheme.vert()));

        printCardDivider("Maintenance Event");
        printCardHighlightedField("Maintenance Type", record.getMaintenanceType(), ConsoleTheme.BRIGHT_CYAN);
        printCardField("Repair Description", record.getRepairDescription());
        printCardField("Parts Replaced", record.getPartsReplaced());
        printCardHighlightedField("Downtime", record.getDowntime(), ConsoleTheme.BRIGHT_YELLOW);
        printCardField("Information Source", record.getInformationSource());

        System.out.println(ConsoleTheme.border(borderBottom));
    }

    public static void printBusTable(List<Bus> buses) {
        if (buses == null || buses.isEmpty()) {
            ConsoleTheme.printWarning("No buses have been recorded yet.");
            return;
        }

        int idWidth = 10;
        int makeWidth = 8;
        int modelWidth = 10;
        int statusWidth = 16;

        for (Bus bus : buses) {
            idWidth = Math.max(idWidth, safe(bus.getBusId()).length());
            makeWidth = Math.max(makeWidth, safe(bus.getMake()).length());
            modelWidth = Math.max(modelWidth, safe(bus.getModel()).length());
            statusWidth = Math.max(statusWidth, ConsoleTheme.statusPlainText(bus.getOperationalStatus()).length());
        }

        idWidth = Math.min(idWidth, 20);
        makeWidth = Math.min(makeWidth, 16);
        modelWidth = Math.min(modelWidth, 20);
        statusWidth = Math.min(statusWidth, 28);

        String topRule = tableRule(ConsoleTheme.tblTopLeft(), ConsoleTheme.teeDown(), ConsoleTheme.tblTopRight(),
                idWidth, makeWidth, modelWidth, statusWidth);
        String midRule = tableRule(ConsoleTheme.teeRight(), ConsoleTheme.cross(), ConsoleTheme.teeLeft(),
                idWidth, makeWidth, modelWidth, statusWidth);
        String botRule = tableRule(ConsoleTheme.tblBotLeft(), ConsoleTheme.teeUp(), ConsoleTheme.tblBotRight(),
                idWidth, makeWidth, modelWidth, statusWidth);

        System.out.println();
        System.out.println(ConsoleTheme.border(topRule));
        System.out.println(
                ConsoleTheme.border(ConsoleTheme.vert())
                + " " + ConsoleTheme.title(ConsoleTheme.padRight("BUS ID", idWidth)) + " "
                + ConsoleTheme.border(ConsoleTheme.vert())
                + " " + ConsoleTheme.title(ConsoleTheme.padRight("MAKE", makeWidth)) + " "
                + ConsoleTheme.border(ConsoleTheme.vert())
                + " " + ConsoleTheme.title(ConsoleTheme.padRight("MODEL", modelWidth)) + " "
                + ConsoleTheme.border(ConsoleTheme.vert())
                + " " + ConsoleTheme.title(ConsoleTheme.padRight("STATUS", statusWidth)) + " "
                + ConsoleTheme.border(ConsoleTheme.vert()));
        System.out.println(ConsoleTheme.border(midRule));

        for (Bus bus : buses) {
            String busId = ConsoleTheme.padRight(ConsoleTheme.truncate(safe(bus.getBusId()), idWidth), idWidth);
            String make = ConsoleTheme.padRight(ConsoleTheme.truncate(safe(bus.getMake()), makeWidth), makeWidth);
            String model = ConsoleTheme.padRight(ConsoleTheme.truncate(safe(bus.getModel()), modelWidth), modelWidth);
            String statusPlain = ConsoleTheme.padRight(
                    ConsoleTheme.truncate(ConsoleTheme.statusPlainText(bus.getOperationalStatus()), statusWidth),
                    statusWidth);
            String statusColored = ConsoleTheme.style(statusPlain, ConsoleTheme.statusColorCode(bus.getOperationalStatus()));

            System.out.println(
                    ConsoleTheme.border(ConsoleTheme.vert())
                    + " " + ConsoleTheme.value(busId) + " "
                    + ConsoleTheme.border(ConsoleTheme.vert())
                    + " " + ConsoleTheme.value(make) + " "
                    + ConsoleTheme.border(ConsoleTheme.vert())
                    + " " + ConsoleTheme.value(model) + " "
                    + ConsoleTheme.border(ConsoleTheme.vert())
                    + " " + statusColored + " "
                    + ConsoleTheme.border(ConsoleTheme.vert()));
        }

        System.out.println(ConsoleTheme.border(botRule));
        System.out.println(ConsoleTheme.muted("  Showing " + buses.size() + (buses.size() == 1 ? " bus" : " buses")));
    }

    public static void printDashboard(Map<String, Integer> counts) {
        String top = ConsoleTheme.dblTopLeft() + ConsoleTheme.repeat(ConsoleTheme.dblHoriz(), CARD_WIDTH)
                + ConsoleTheme.dblTopRight();
        String mid = ConsoleTheme.dblTeeRight() + ConsoleTheme.repeat(ConsoleTheme.dblHoriz(), CARD_WIDTH)
                + ConsoleTheme.dblTeeLeft();
        String bot = ConsoleTheme.dblBotLeft() + ConsoleTheme.repeat(ConsoleTheme.dblHoriz(), CARD_WIDTH)
                + ConsoleTheme.dblBotRight();

        System.out.println();
        System.out.println(ConsoleTheme.border(top));
        System.out.println(
                ConsoleTheme.border(ConsoleTheme.dblVert())
                + ConsoleTheme.title(ConsoleTheme.center("FLEET OPERATIONAL STATUS DASHBOARD", CARD_WIDTH))
                + ConsoleTheme.border(ConsoleTheme.dblVert()));
        System.out.println(ConsoleTheme.border(mid));

        int total = 0;
        for (Integer count : counts.values()) {
            total += count == null ? 0 : count;
        }

        int barWidth = 22;
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            String status = entry.getKey();
            int count = entry.getValue() == null ? 0 : entry.getValue();
            double pct = total == 0 ? 0.0 : (count * 100.0) / total;
            int filled = total == 0 ? 0 : (int) Math.round((count * (double) barWidth) / total);
            filled = Math.max(0, Math.min(barWidth, filled));

            String color = ConsoleTheme.statusColorCode(status);
            String labelText = ConsoleTheme.padRight(ConsoleTheme.statusPlainText(status), 27);
            String barText = ConsoleTheme.style(ConsoleTheme.repeat(ConsoleTheme.barFull(), filled), color)
                    + ConsoleTheme.muted(ConsoleTheme.repeat(ConsoleTheme.barEmpty(), barWidth - filled));
            String numbersPlain = String.format(Locale.ROOT, "%4d (%5.1f%%)", count, pct);

            // Width check: 1 + 27 + 2 + 22 + 2 + 13 + 3 = 70
            int used = 1 + 27 + 2 + barWidth + 2 + numbersPlain.length();
            int trailing = Math.max(1, CARD_WIDTH - used);

            System.out.println(
                    ConsoleTheme.border(ConsoleTheme.dblVert())
                    + " "
                    + ConsoleTheme.style(labelText, color)
                    + "  "
                    + barText
                    + "  "
                    + ConsoleTheme.value(numbersPlain)
                    + ConsoleTheme.repeat(" ", trailing)
                    + ConsoleTheme.border(ConsoleTheme.dblVert()));
        }

        System.out.println(ConsoleTheme.border(mid));
        String totalLabel = ConsoleTheme.padRight("Total Fleet (with status)", 27);
        String totalCount = ConsoleTheme.padLeft(String.valueOf(total), 4) + " (100.0%)";
        int totalTrailing = Math.max(1, CARD_WIDTH - (1 + 27 + 2 + barWidth + 2 + totalCount.length()));
        System.out.println(
                ConsoleTheme.border(ConsoleTheme.dblVert())
                + " "
                + ConsoleTheme.bold(totalLabel)
                + "  "
                + ConsoleTheme.repeat(" ", barWidth)
                + "  "
                + ConsoleTheme.title(totalCount)
                + ConsoleTheme.repeat(" ", totalTrailing)
                + ConsoleTheme.border(ConsoleTheme.dblVert()));
        System.out.println(ConsoleTheme.border(bot));
    }

    /** Prints a single compact fleet-status summary bar for the main menu header. */
    public static void printMiniSummary(Map<String, Integer> counts, int totalBuses) {
        int inService = counts.getOrDefault("In Service", 0);
        int outOfService = counts.getOrDefault("Out of Service", 0);
        int maintenance = counts.getOrDefault("Under Maintenance/Repair", 0);
        String sep = ConsoleTheme.muted("  " + ConsoleTheme.vert() + "  ");

        System.out.println("  "
                + ConsoleTheme.label("Fleet: ") + ConsoleTheme.value(String.valueOf(totalBuses))
                + sep
                + ConsoleTheme.success(ConsoleTheme.bullet() + " " + inService + " In Service")
                + sep
                + ConsoleTheme.warning(ConsoleTheme.warnMark() + " " + maintenance + " Maint")
                + sep
                + ConsoleTheme.danger(ConsoleTheme.crossMark() + " " + outOfService + " Out"));
    }

    private static void printCardDivider(String sectionTitle) {
        String title = " " + sectionTitle + " ";
        int remaining = Math.max(2, CARD_WIDTH - 1 - title.length());
        System.out.println(
                ConsoleTheme.border(ConsoleTheme.teeRight() + ConsoleTheme.horiz())
                + ConsoleTheme.muted(title)
                + ConsoleTheme.border(ConsoleTheme.repeat(ConsoleTheme.horiz(), remaining) + ConsoleTheme.teeLeft()));
    }

    private static void printCardFieldIfAvailable(String label, String value) {
        if (value != null && !value.trim().isEmpty()) {
            printCardHighlightedField(label, value, ConsoleTheme.BRIGHT_WHITE);
        }
    }

    private static void printCardField(String label, String value) {
        boolean missing = value == null || value.trim().isEmpty();
        String display = missing ? "Pending confirmation" : value.trim();
        String color = missing ? ConsoleTheme.MUTED : ConsoleTheme.BRIGHT_WHITE;
        printCardHighlightedField(label, display, color);
    }

    private static void printCardStatusField(String label, String status) {
        String plain = ConsoleTheme.statusPlainText(status);
        String color = ConsoleTheme.statusColorCode(status);
        printCardHighlightedField(label, plain, color);
    }

    private static void printCardHighlightedField(String label, String value, String valueColor) {
        String safeValue = (value == null || value.trim().isEmpty()) ? "Pending confirmation" : value.trim();
        List<String> wrapped = ConsoleTheme.wrapText(safeValue, VALUE_WIDTH);
        String paddedLabel = ConsoleTheme.padRight(label, LABEL_WIDTH);

        for (int i = 0; i < wrapped.size(); i++) {
            String lineValue = ConsoleTheme.padRight(wrapped.get(i), VALUE_WIDTH);
            if (i == 0) {
                System.out.println(
                        ConsoleTheme.border(ConsoleTheme.vert())
                        + " "
                        + ConsoleTheme.label(paddedLabel)
                        + ConsoleTheme.muted(" : ")
                        + ConsoleTheme.style(lineValue, valueColor)
                        + " "
                        + ConsoleTheme.border(ConsoleTheme.vert()));
            } else {
                System.out.println(
                        ConsoleTheme.border(ConsoleTheme.vert())
                        + " "
                        + ConsoleTheme.repeat(" ", LABEL_WIDTH + 3)
                        + ConsoleTheme.style(lineValue, valueColor)
                        + " "
                        + ConsoleTheme.border(ConsoleTheme.vert()));
            }
        }
    }

    private static String tableRule(String left, String join, String right, int... widths) {
        StringBuilder builder = new StringBuilder();
        builder.append(left);
        for (int i = 0; i < widths.length; i++) {
            builder.append(ConsoleTheme.repeat(ConsoleTheme.horiz(), widths[i] + 2));
            builder.append(i < widths.length - 1 ? join : right);
        }
        return builder.toString();
    }

    private static String safe(String value) {
        return value == null || value.trim().isEmpty() ? "Pending" : value.trim();
    }
}
