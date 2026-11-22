package com.novacalc.app.math;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Optional, offline, side-effect-free everyday calculator workflows.
 * Not part of any manufacturer's physical-key simulation. No live exchange rates,
 * taxes, financial advice or device state are read or modified here.
 * Monetary input and output are in the user's own consistent currency.
 */
public final class PracticalMath {
    private PracticalMath() {}

    public enum Tool {
        CHECKOUT("Retail checkout", "Shopping & bills", "Unit price", "Quantity", "Discount %", "Sales tax %"),
        TAX_INCLUDED("Tax included in price", "Shopping & bills", "Tax-inclusive total", "Tax rate %"),
        TIP_SPLIT("Restaurant bill split", "Shopping & bills", "Bill before tip", "Tip %", "People"),
        UNIT_PRICE("Compare unit prices", "Shopping & bills", "Item A price", "Item A amount (same unit)", "Item B price", "Item B amount (same unit)"),
        PROFIT("Profit / margin / markup", "Shopping & bills", "Cost per item", "Selling price per item", "Units sold"),
        PERCENT_CHANGE("Percentage change", "Shopping & bills", "Original value", "New value"),
        LOAN("Loan payment + balance", "Finance", "Loan principal", "Annual interest % (nominal)", "Term in years", "Payments already made"),
        SAVINGS("Savings projection", "Finance", "Starting balance", "Monthly contribution (end of month)", "Annual growth % (effective)", "Years"),
        TRIP_FUEL("Fuel and trip cost", "Travel & home", "Total distance (km)", "Fuel economy (km/L)", "Fuel price per litre"),
        TRIP_TIME("Travel duration", "Travel & home", "Distance (km)", "Average moving speed (km/h)", "Stops (minutes)"),
        ENERGY("Electricity cost", "Travel & home", "Power (watts)", "Hours used per day", "Days", "Cost per kWh"),
        RECIPE("Scale a recipe", "Travel & home", "Original servings", "Wanted servings", "Ingredient amount"),
        COVERAGE("Paint / tiles estimate", "Travel & home", "Area (m²)", "Coverage per pack (m²)", "Waste allowance %"),
        OHM("Ohm's law & power", "Engineering", "Voltage (V)", "Resistance (ohms)", "Use time (hours)"),
        CONVERT("Unit conversion", "Engineering", "Amount"),
        PERCENT_OF("Percent of an amount", "Shopping & bills", "Amount", "Percent");

        public final String label,category;
        public final String[] fields;
        Tool(String label,String category,String... fields){this.label=label;this.category=category;this.fields=fields.clone();}
    }

    public enum Conversion {
        KM_MILES("Kilometres → miles","mi",1.0/1.609344,0),
        MILES_KM("Miles → kilometres","km",1.609344,0),
        METRES_FEET("Metres → feet","ft",1.0/0.3048,0),
        FEET_METRES("Feet → metres","m",0.3048,0),
        KG_LB("Kilograms → pounds","lb",1.0/0.45359237,0),
        LB_KG("Pounds → kilograms","kg",0.45359237,0),
        CELSIUS_F("Celsius → Fahrenheit","°F",9.0/5,32),
        F_CELSIUS("Fahrenheit → Celsius","°C",5.0/9,-32.0*5/9),
        LITRES_US_GAL("Litres → US gallons","US gal",1.0/3.785411784,0),
        US_GAL_LITRES("US gallons → litres","L",3.785411784,0),
        SQM_SQFT("Square metres → square feet","ft²",1.0/0.09290304,0),
        SQFT_SQM("Square feet → square metres","m²",0.09290304,0),
        KPH_MPH("km/h → mph","mph",1.0/1.609344,0),
        MPH_KPH("mph → km/h","km/h",1.609344,0);
        public final String label,unit;
        private final double scale,offset;
        Conversion(String label,String unit,double scale,double offset){
            this.label=label;this.unit=unit;this.scale=scale;this.offset=offset;
        }
        public double convert(double value){return finite(value*scale+offset,"Conversion overflow");}
    }

    public static final class Result {
        public final String title;
        private final LinkedHashMap<String,Double> values=new LinkedHashMap<>();
        private final LinkedHashMap<String,String> units=new LinkedHashMap<>();
        private String note="";
        Result(String title){this.title=title;}
        Result put(String label,double value,String unit){
            values.put(label,finite(value,label+" exceeds supported range"));units.put(label,unit);return this;
        }
        Result note(String detail){note=detail;return this;}
        public double get(String label){
            Double value=values.get(label);
            if(value==null)throw new IllegalArgumentException("Unknown result: "+label);
            return value;
        }
        public Map<String,Double> values(){return Collections.unmodifiableMap(values);}
        public String display(){
            StringBuilder b=new StringBuilder();
            for(Map.Entry<String,Double> entry:values.entrySet()){
                String unit=units.get(entry.getKey());
                b.append(entry.getKey()).append(": ")
                 .append(number(entry.getValue(),"money".equals(unit)?2:6));
                if(unit!=null&&!unit.isEmpty()&&!"money".equals(unit)&&!"money6".equals(unit))b.append(" ").append(unit);
                b.append('\n');
            }
            if(!note.isEmpty())b.append('\n').append(note);
            return b.toString().trim();
        }
    }

    /** Independent of device locale: comma in an input is never silently
     * interpreted as a decimal/field separator. Currency is not assumed. */
    public static double parse(String input,String label){
        if(input==null||input.trim().isEmpty())throw new IllegalArgumentException(label+": enter a number");
        final double value;
        try{value=Double.parseDouble(input.trim());}
        catch(NumberFormatException bad){throw new IllegalArgumentException(label+": invalid number");}
        if(!Double.isFinite(value))throw new IllegalArgumentException(label+": finite number required");
        if(Math.abs(value)>1.0e12)throw new IllegalArgumentException(label+": outside ±1 trillion range");
        return value;
    }
    private static double finite(double v,String message){
        if(!Double.isFinite(v))throw new IllegalArgumentException(message);
        return v;
    }
    private static double nonnegative(double x,String label){
        if(x<0)throw new IllegalArgumentException(label+" must be at least zero");return x;
    }
    private static double positive(double x,String label){
        if(x<=0)throw new IllegalArgumentException(label+" must be greater than zero");return x;
    }
    private static double percent(double x,String label){
        if(x<0||x>100)throw new IllegalArgumentException(label+" must be between 0 and 100%");return x/100.0;
    }
    private static double rate(double x,String label){
        if(x<0||x>1000)throw new IllegalArgumentException(label+" must be between 0 and 1000%");return x/100.0;
    }
    private static int wholePositive(double x,String label,int max){
        if(x<1||x>max||x!=Math.rint(x))throw new IllegalArgumentException(label+" must be a whole number from 1 to "+max);
        return (int)x;
    }
    private static String number(double n,int digits){
        if(n==0.0)n=0.0; // remove negative zero
        return String.format(Locale.US,"%,."+digits+"f",n);
    }

    public static Result calculate(Tool tool,String... inputs){
        return calculate(tool,null,inputs);
    }
    public static Result calculate(Tool tool,Conversion conversion,String... inputs){
        if(tool==null)throw new IllegalArgumentException("Select a tool");
        if(inputs==null||inputs.length!=tool.fields.length)
            throw new IllegalArgumentException("Expected "+tool.fields.length+" fields for "+tool.label);
        double[] a=new double[inputs.length];
        for(int i=0;i<a.length;i++)a[i]=parse(inputs[i],tool.fields[i]);
        Result r=new Result(tool==Tool.CONVERT&&conversion!=null?conversion.label:tool.label);
        double p,q,t,u,v,n;
        switch(tool){
            case CHECKOUT:
                p=nonnegative(a[0],"Unit price");q=positive(a[1],"Quantity");
                t=percent(a[2],"Discount");u=rate(a[3],"Sales tax");
                v=finite(p*q,"Subtotal overflow");n=v*(1-t);
                return r.put("Subtotal",v,"money").put("Discount",v*t,"money")
                    .put("After discount",n,"money").put("Tax",n*u,"money")
                    .put("Total",n*(1+u),"money")
                    .note("Discount is applied before tax. All amounts use your input currency.");
            case TAX_INCLUDED:
                p=nonnegative(a[0],"Tax-inclusive total");t=rate(a[1],"Tax rate");
                q=p/(1+t);
                return r.put("Before tax",q,"money").put("Tax included",p-q,"money")
                    .put("Total",p,"money").note("Extracts included tax; it does not add tax again.");
            case TIP_SPLIT:
                p=nonnegative(a[0],"Bill");t=rate(a[1],"Tip");
                n=wholePositive(a[2],"People",10000);q=p*t;
                return r.put("Tip",q,"money").put("Total bill",p+q,"money")
                    .put("Per person",(p+q)/n,"money")
                    .note("Equal split before payment-provider rounding.");
            case UNIT_PRICE:
                p=nonnegative(a[0],"Item A price")/positive(a[1],"Item A size");
                q=nonnegative(a[2],"Item B price")/positive(a[3],"Item B size");
                return r.put("A per unit",p,"money6").put("B per unit",q,"money6")
                    .put("Difference per unit",Math.abs(p-q),"money6")
                    .note(p<q?"Item A costs less per unit.":p>q?"Item B costs less per unit.":"Both have the same unit price.");
            case PROFIT:
                p=nonnegative(a[0],"Cost per item");q=positive(a[1],"Selling price");
                n=positive(a[2],"Units sold");v=(q-p)*n;
                r.put("Revenue",q*n,"money").put("Total cost",p*n,"money")
                    .put("Gross profit",v,"money").put("Gross margin",100*(q-p)/q,"%");
                if(p!=0)r.put("Markup on cost",100*(q-p)/p,"%");
                return r.note(p==0?"Markup is undefined when cost is zero.":
                    "Margin divides by sale price; markup divides by cost.");
            case PERCENT_CHANGE:
                if(a[0]==0)throw new IllegalArgumentException("Original value cannot be zero");
                return r.put("Change",a[1]-a[0],"")
                    .put("Percent change",100*(a[1]-a[0])/Math.abs(a[0]),"%");
            case PERCENT_OF:
                return r.put("Percent amount",a[0]*a[1]/100,"money")
                    .put("Remaining amount",a[0]*(1-a[1]/100),"money")
                    .note("Signed percentages are supported. Enter 20 for 20%.");
            case LOAN:
                p=positive(a[0],"Loan principal");q=rate(a[1],"Annual interest");
                t=positive(a[2],"Term");
                if(t>100||t*12!=Math.rint(t*12))throw new IllegalArgumentException("Term must be whole months, at most 100 years");
                int months=(int)Math.round(t*12);
                int paid=(int)a[3];
                if(a[3]!=paid||paid<0||paid>months)throw new IllegalArgumentException("Payments made must be 0 to "+months+" whole months");
                u=q/12;
                double payment=u==0?p/months:p*u/(-Math.expm1(-months*Math.log1p(u)));
                // Calculate remaining balance from the remaining annuity,
                // avoiding catastrophic cancellation of two huge terms.
                double balance=paid==months?0:u==0?p*(months-paid)/(double)months:
                    payment*(-Math.expm1(-(months-paid)*Math.log1p(u)))/u;
                balance=Math.max(0,balance);
                return r.put("Monthly payment",payment,"money").put("Total repayments",payment*months,"money")
                    .put("Total interest",payment*months-p,"money").put("Balance after payments",balance,"money")
                    .note("Fixed-rate estimate, nominal APR compounded monthly; excludes fees and rounding adjustments.");
            case SAVINGS:
                p=nonnegative(a[0],"Starting balance");q=nonnegative(a[1],"Monthly contribution");
                if(a[2]<=-100||a[2]>1000)throw new IllegalArgumentException("Annual growth must be > -100% and <= 1000%");
                t=nonnegative(a[3],"Years");
                if(t>100||t*12!=Math.rint(t*12))throw new IllegalArgumentException("Years must be whole months, at most 100");
                months=(int)Math.round(t*12);
                u=Math.expm1(Math.log1p(a[2]/100)/12);
                v=Math.exp(months*Math.log1p(u));
                double deposits=u==0?q*months:q*Math.expm1(months*Math.log1p(u))/u;
                return r.put("Projected balance",p*v+deposits,"money")
                    .put("Total contributions",p+q*months,"money")
                    .put("Estimated growth",p*v+deposits-p-q*months,"money")
                    .note("End-of-month deposits; effective annual growth, not a guaranteed return.");
            case TRIP_FUEL:
                p=nonnegative(a[0],"Distance");q=positive(a[1],"Fuel economy");
                t=nonnegative(a[2],"Fuel price");
                return r.put("Fuel required",p/q,"L").put("Estimated cost",p/q*t,"money")
                    .note("Enter the full distance, including the return journey if needed.");
            case TRIP_TIME:
                p=nonnegative(a[0],"Distance");q=positive(a[1],"Speed");
                t=nonnegative(a[2],"Stop minutes");
                v=p/q+t/60;
                return r.put("Moving hours",p/q,"h").put("Total hours",v,"h")
                    .put("Total minutes",v*60,"min")
                    .note("Average speed is while moving; excludes traffic variation.");
            case ENERGY:
                p=nonnegative(a[0],"Power");q=nonnegative(a[1],"Hours/day");
                if(q>24)throw new IllegalArgumentException("Hours/day cannot exceed 24");
                t=nonnegative(a[2],"Days");u=nonnegative(a[3],"Cost per kWh");
                v=p/1000*q*t;
                return r.put("Energy",v,"kWh").put("Estimated cost",v*u,"money")
                    .note("Assumes constant power and a flat energy tariff; excludes fixed fees.");
            case RECIPE:
                p=positive(a[0],"Original servings");q=positive(a[1],"Wanted servings");
                t=nonnegative(a[2],"Ingredient amount");
                return r.put("Scale factor",q/p,"×").put("New ingredient amount",t*q/p,"")
                    .note("Use the same unit as the original ingredient amount.");
            case COVERAGE:
                p=nonnegative(a[0],"Area");q=positive(a[1],"Coverage per pack");
                t=rate(a[2],"Waste allowance");v=p*(1+t);
                return r.put("Allowanced area",v,"m²")
                    .put("Packs required",Math.ceil(v/q),"packs")
                    .note("Round up to whole packs; check coats, obstacles and product coverage.");
            case OHM:
                p=nonnegative(a[0],"Voltage");q=positive(a[1],"Resistance");
                t=nonnegative(a[2],"Use time");v=p/q;
                return r.put("Current",v,"A").put("Power",p*v,"W")
                    .put("Energy",p*v*t/1000,"kWh")
                    .note("Ideal DC resistive-load calculation, not a mains safety assessment.");
            case CONVERT:
                if(conversion==null)throw new IllegalArgumentException("Select conversion direction and units");
                return r.put("Converted value",conversion.convert(a[0]),conversion.unit)
                    .note("Uses exact internationally defined conversion factors where applicable.");
            default:throw new IllegalArgumentException("Unknown tool");
        }
    }
}
