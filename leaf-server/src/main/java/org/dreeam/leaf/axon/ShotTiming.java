package org.dreeam.leaf.axon;

/**
 * AxonLeaf: chwila nadejścia pakietu od gracza. Pakiety są odbierane w wątku sieciowym, a obsługiwane w wątku
 * serwera dopiero gdy ten ma wolną chwilę, więc strzał "z kliknięcia" może być liczony nawet kilkadziesiąt ms
 * po tym, jak gracz kliknął (więcej przy dużym MSPT). Ta klasa zapamiętuje moment nadejścia pakietu, który właśnie
 * jest obsługiwany, żeby plugin (AxonGuns) mógł dodatkowo cofnąć hitboxy o to opóźnienie.
 *
 * <p>STABILNE API: AxonGuns woła {@link #queueDelayMs()} przez refleksję. Nie zmieniać sygnatury bez zmiany tam.</p>
 * Wartości mają sens tylko w wątku serwera, wewnątrz obsługi pakietu (np. w zdarzeniu interakcji).
 */
public final class ShotTiming {

    /** Dotykane wyłącznie z wątku serwera. */
    private static long currentArrivalNanos;

    private ShotTiming() {
    }

    /** Wołane przez silnik tuż przed obsługą pakietu. */
    public static void begin(final long arrivalNanos) {
        currentArrivalNanos = arrivalNanos;
    }

    /** Wołane przez silnik tuż po obsłudze pakietu. */
    public static void end() {
        currentArrivalNanos = 0L;
    }

    /** {@code System.nanoTime()} nadejścia obsługiwanego pakietu albo 0, gdy nie obsługujemy pakietu. */
    public static long arrivalNanos() {
        return currentArrivalNanos;
    }

    /**
     * Ile milisekund pakiet czekał w kolejce na wątek serwera. 0, gdy nie jesteśmy w obsłudze pakietu
     * (np. w ticku), więc strzały z ticka nie dostają dodatkowej kompensacji.
     */
    public static double queueDelayMs() {
        final long arrival = currentArrivalNanos;
        return arrival == 0L ? 0.0 : Math.max(0L, System.nanoTime() - arrival) / 1_000_000.0;
    }
}
