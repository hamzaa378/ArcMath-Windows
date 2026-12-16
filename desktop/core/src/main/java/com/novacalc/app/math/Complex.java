package com.novacalc.app.math;

import java.util.Locale;

/** Immutable complex number, independent of the Android framework. */
public final class Complex {
    public static final Complex ZERO = new Complex(0, 0);
    public static final Complex ONE = new Complex(1, 0);
    public static final Complex I = new Complex(0, 1);
    public final double re;
    public final double im;

    public Complex(double re, double im) { this.re = re; this.im = im; }
    public static Complex real(double x) { return new Complex(x, 0); }
    public Complex add(Complex b) { return new Complex(re + b.re, im + b.im); }
    public Complex sub(Complex b) { return new Complex(re - b.re, im - b.im); }
    public Complex neg() { return new Complex(-re, -im); }
    public Complex mul(Complex b) { return new Complex(re * b.re - im * b.im, re * b.im + im * b.re); }
    public Complex scale(double s) { return new Complex(re * s, im * s); }
    public Complex div(Complex b) {
        if (b.re == 0 && b.im == 0) throw new ArithmeticException("Division by zero");
        // Scaled division avoids overflow for many large inputs.
        if (Math.abs(b.re) >= Math.abs(b.im)) {
            double r = b.im / b.re, d = b.re + b.im * r;
            return new Complex((re + im * r) / d, (im - re * r) / d);
        }
        double r = b.re / b.im, d = b.im + b.re * r;
        return new Complex((re * r + im) / d, (im * r - re) / d);
    }
    public double abs() { return Math.hypot(re, im); }
    public double arg() { return Math.atan2(im, re); }
    public Complex conj() { return new Complex(re, -im); }
    public Complex exp() { double e = Math.exp(re); return new Complex(e * Math.cos(im), e * Math.sin(im)); }
    public Complex log() { if (abs() == 0) throw new ArithmeticException("Log of zero"); return new Complex(Math.log(abs()), arg()); }
    public Complex pow(Complex p) {
        if (re == 0 && im == 0) {
            if (p.im == 0 && p.re > 0) return ZERO;
            throw new ArithmeticException("Undefined zero power");
        }
        if(im==0&&p.im==0&&(re>0||p.re==Math.rint(p.re)))return real(Math.pow(re,p.re));
        return log().mul(p).exp();
    }
    public Complex sqrt() {
        double a = abs();
        return new Complex(Math.sqrt(Math.max(0, (a + re) / 2)), Math.copySign(Math.sqrt(Math.max(0, (a - re) / 2)), im == 0 ? 1.0 : im));
    }
    public Complex sin() { return new Complex(Math.sin(re) * Math.cosh(im), Math.cos(re) * Math.sinh(im)); }
    public Complex cos() { return new Complex(Math.cos(re) * Math.cosh(im), -Math.sin(re) * Math.sinh(im)); }
    public Complex tan() { return sin().div(cos()); }
    public Complex asin() {
        // -i log(iz + sqrt(1-z²))
        Complex x = I.mul(this).add(ONE.sub(mul(this)).sqrt()).log();
        return new Complex(x.im, -x.re);
    }
    public Complex acos() { return real(Math.PI / 2).sub(asin()); }
    public Complex atan() {
        // (i/2) [log(1-iz) - log(1+iz)]
        Complex z = I.mul(this);
        Complex d = ONE.sub(z).log().sub(ONE.add(z).log());
        return I.mul(d).scale(0.5);
    }
    public Complex sinh() { return exp().sub(neg().exp()).scale(0.5); }
    public Complex cosh() { return exp().add(neg().exp()).scale(0.5); }
    public Complex tanh() { return sinh().div(cosh()); }
    public boolean finite() { return Double.isFinite(re) && Double.isFinite(im); }
    private static String num(double d) {
        if (Math.abs(d) < 1e-12) d = 0;
        if (d == Math.rint(d) && Math.abs(d) < 1e13) return String.format(Locale.US, "%.0f", d);
        return String.format(Locale.US, "%.10g", d);
    }
    @Override public String toString() {
        double r = Math.abs(re) < 1e-11 ? 0 : re;
        double m = Math.abs(im) < 1e-11 ? 0 : im;
        if (m == 0) return num(r);
        if (r == 0) return num(m) + "i";
        return num(r) + (m < 0 ? " - " : " + ") + num(Math.abs(m)) + "i";
    }
}
