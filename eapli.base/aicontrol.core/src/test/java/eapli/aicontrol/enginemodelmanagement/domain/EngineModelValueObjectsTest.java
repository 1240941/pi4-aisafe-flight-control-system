package eapli.aicontrol.enginemodelmanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EngineModelValueObjectsTest {

    @Test
    void nameManufacturerAndFuelTrimAndValidate() {
        assertEquals("CFM56-7B", new EngineModelName("  CFM56-7B ").value());
        assertEquals("CFM International", new ManufacturerName("  CFM International ").value());
        assertEquals("Jet A-1", new FuelType("  Jet A-1 ").value());

        assertThrows(IllegalArgumentException.class, () -> new EngineModelName(" "));
        assertThrows(IllegalArgumentException.class, () -> new ManufacturerName(" "));
        assertThrows(IllegalArgumentException.class, () -> new FuelType(" "));
    }

    @Test
    void numericValueObjectsValidatePositiveValues() {
        assertEquals(121.4, new Power(121.4).value());
        assertEquals(0.86, new Efficiency(0.86).value());

        assertThrows(IllegalArgumentException.class, () -> new Power(0));
        assertThrows(IllegalArgumentException.class, () -> new Efficiency(0));
    }

    @Test
    void valueObjectsEqualityAndHashCodeWork() {
        final EngineModelName a = new EngineModelName("CFM56-7B");
        final EngineModelName b = new EngineModelName("CFM56-7B");
        final EngineModelName cName = new EngineModelName("GE90-115B");
        final ManufacturerName cMan = new ManufacturerName("CFM International");
        final ManufacturerName dMan = new ManufacturerName("CFM International");
        final ManufacturerName eMan = new ManufacturerName("GE Aerospace");
        final FuelType f1 = new FuelType("Jet A-1");
        final FuelType f2 = new FuelType("Jet A-1");
        final FuelType f3 = new FuelType("Jet A");
        final Power p1 = new Power(121.4);
        final Power p2 = new Power(121.4);
        final Power p3 = new Power(560.0);
        final Efficiency ef1 = new Efficiency(0.86);
        final Efficiency ef2 = new Efficiency(0.86);
        final Efficiency ef3 = new Efficiency(0.78);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals("CFM56-7B", a.toString());
        assertEquals(false, a.equals(cName));
        assertEquals(false, a.equals("x"));
        assertEquals(cMan, dMan);
        assertEquals(cMan.hashCode(), dMan.hashCode());
        assertEquals(false, cMan.equals(eMan));
        assertEquals("CFM International", cMan.toString());
        assertEquals(f1, f2);
        assertEquals(f1.hashCode(), f2.hashCode());
        assertEquals(false, f1.equals(f3));
        assertEquals("Jet A-1", f1.toString());
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
        assertEquals(false, p1.equals(p3));
        assertEquals("121.4", p1.toString());
        assertEquals(ef1, ef2);
        assertEquals(ef1.hashCode(), ef2.hashCode());
        assertEquals(false, ef1.equals(ef3));
        assertEquals("0.86", ef1.toString());
    }
}
