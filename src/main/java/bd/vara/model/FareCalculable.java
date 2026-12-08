package bd.vara.model;

/**
 * Polymorphic contract implemented by every Bangladesh transport mode.
 */
public interface FareCalculable {

    String getId();

    boolean isApplicable(RouteContext context);

    FareQuote calculateFare(RouteContext context);
}
