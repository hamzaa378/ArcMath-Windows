package com.novacalc.desktop;
/** Desktop availability is intentionally separate from Android task IDs.
 * Exposing a related menu is not an implementation of the named task. */
final class AdvancedDesktopRoutes {
    enum Availability { READY, LIMITED, NOT_PORTED }
    record Route(Availability availability,String detail){}
    private static Route ready(String d){return new Route(Availability.READY,d);}
    private static Route limited(String d){return new Route(Availability.LIMITED,d);}
    private static Route missing(String d){return new Route(Availability.NOT_PORTED,d);}
    static Route route(int id){
        return switch(id){
            case 0,12 -> ready("Graph workbench and its analysis commands");
            case 1,14 -> ready("Linked spreadsheet / graph notebook");
            case 2 -> missing("Interactive geometry canvas is not available on desktop");
            case 3,18 -> limited("Exact polynomial CAS and elementary derivative; not a general CAS");
            case 4 -> missing("Math scripting / programs not ported");
            case 5 -> ready("Recent Advanced calculation expressions");
            case 6 -> missing("Copy/export complete workspace not ported (graph slots can be saved)");
            case 7 -> ready("Choose one of three local graph-save slots");
            case 8 -> ready("Choose a saved graph slot to restore");
            case 9,10,32 -> missing("Complete snapshot import, review and undo import not ported");
            case 11 -> ready("Advanced-only quick tools and preferences");
            case 13 -> ready("Create a 3D height-field surface z=f(x,y)");
            case 15 -> ready("Surface menu, saved surface slots");
            case 16,22 -> missing("Implicit 3D mesh / isosurface not ported");
            case 17 -> missing("Geometry constraint solver not ported");
            case 19 -> missing("Hypothesis-test and confidence-interval workflow not ported as a dedicated tool");
            case 20 -> limited("Normal, binomial and Poisson probabilities; not distribution plotting");
            case 21 -> ready("Choose regression model for XY data");
            case 23,24,25 -> missing("Versioned history checkpoint / undo / redo not ported");
            case 26 -> missing("Multiple-predictor regression not ported");
            case 27 -> ready("Function / plot inventory and editor");
            case 28 -> limited("Linked parameter preview slider; no autonomous animation");
            case 29 -> limited("Three local graph slots, not named complete projects");
            case 30 -> ready("Graph workbench with a graph-value table command");
            case 31,33 -> missing("Dedicated uncertainty propagation workflow not ported");
            case 34 -> limited("Read-only integrity audit, not a full recovery vault");
            case 35 -> limited("Matrix and linear-system operations; no general multivariable calculus");
            case 36 -> ready("Batch evaluate up to 500 values and export CSV");
            case 37 -> ready("Linked parameter study preview / apply");
            case 38 -> ready("Named XY dataset library with CSV and checksums");
            case 39 -> ready("Read-only integrity audit");
            default -> throw new IllegalArgumentException("Unknown Advanced task "+id);
        };
    }
}
