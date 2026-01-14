package DCS_FuzzyLab;

import java.util.ArrayList;
import Components.Activation;
import Components.Condition;
import Components.GuardMapping;
import Components.PetriNet;
import Components.PetriNetWindow;
import Components.PetriTransition;
import DataObjects.DataFuzzy;
import DataOnly.FLRS;
import DataOnly.FV;
import DataOnly.Fuzzy;
import DataOnly.PlaceNameWithWeight;
import Enumerations.FZ;
import Enumerations.LogicConnector;
import Enumerations.TransitionCondition;
import Enumerations.TransitionOperation;

public class InversorEx2 {
    public static void main(String[] args) {
        PetriNet pn = new PetriNet();
        pn.PetriNetName = "InversorEx2";
        pn.NetworkPort = 1083;

        // FLRS Table 1 - FLRS Example
        // Rows: x1 (NL, NM, ZR, PM, PL) vs Columns: x2 (NL, NM, ZR, PM, PL)
        // Each entry represents (output1, output2)
        FLRS flrs2x2 = new FLRS(
                // Row NL (x1=NL)
                new FV(FZ.PL, FZ.PL),
                new FV(FZ.PM, FZ.NL),
                new FV(FZ.ZR, FZ.ZR),
                new FV(FZ.NL, FZ.PL),
                new FV(FZ.ZR, FZ.PL),

                // Row NM (x1=NM)
                new FV(FZ.PL, FZ.PM),
                new FV(FZ.NM, FZ.ZR),
                new FV(FZ.PL, FZ.NM),
                new FV(FZ.PL, FZ.NM),
                new FV(FZ.NM, FZ.PL),

                // Row ZR (x1=ZR)
                new FV(FZ.NL, FZ.PM),
                new FV(FZ.PL, FZ.NM),
                new FV(FZ.ZR, FZ.ZR),
                new FV(FZ.ZR, FZ.NM),
                new FV(FZ.PL, FZ.ZR),

                // Row PM (x1=PM)
                new FV(FZ.ZR, FZ.PL),
                new FV(FZ.ZR, FZ.PM),
                new FV(FZ.NM, FZ.PM),
                new FV(FZ.PM, FZ.PM),
                new FV(FZ.NL, FZ.NL),

                // Row PL (x1=PL)
                new FV(FZ.PM, FZ.ZR),
                new FV(FZ.PM, FZ.NM),
                new FV(FZ.ZR, FZ.ZR),
                new FV(FZ.NM, FZ.ZR),
                new FV(FZ.PL, FZ.NM)
        );

        flrs2x2.Print();

        // Example inputs: x1=0.3 and x2=0.7
        DataFuzzy p1 = new DataFuzzy();
        p1.SetName("x1");
        p1.SetValue(new Fuzzy(0.1F));
        pn.PlaceList.add(p1);

        DataFuzzy p2 = new DataFuzzy();
        p2.SetName("x2");
        p2.SetValue(new Fuzzy(0.2F));
        pn.PlaceList.add(p2);

        // Output places
        DataFuzzy p3 = new DataFuzzy();
        p3.SetName("x3");
        pn.PlaceList.add(p3);

        DataFuzzy p4 = new DataFuzzy();
        p4.SetName("x4");
        pn.PlaceList.add(p4);

        // T1 ------------------------------------------------
        PetriTransition t1 = new PetriTransition(pn);
        t1.TransitionName = "T1";
        t1.InputPlaceName.add("x1");
        t1.InputPlaceName.add("x2");

        Condition T1Ct1 = new Condition(t1, "x1", TransitionCondition.NotNull);
        Condition T1Ct2 = new Condition(t1, "x2", TransitionCondition.NotNull);
        T1Ct1.SetNextCondition(LogicConnector.AND, T1Ct2);

        GuardMapping grdT1 = new GuardMapping();
        grdT1.condition = T1Ct1;

        // Coefficients: w1=2 and w2=3
        // x'1 = x1 * w1 = 0.3 * 2 = 0.6
        // x'2 = x2 * w2 = 0.7 * 3 = 2.1 => clamped to 1.0
        ArrayList<PlaceNameWithWeight> input = new ArrayList<>();
        input.add(new PlaceNameWithWeight("x1", 1F));  // w1 = 2
        input.add(new PlaceNameWithWeight("x2", -1F));  // w2 = 3

        ArrayList<String> twoOutput = new ArrayList<>();
        twoOutput.add("x3");
        twoOutput.add("x4");

        grdT1.Activations.add(new Activation(t1, flrs2x2, input, TransitionOperation.FLRS, twoOutput));

        t1.GuardMappingList.add(grdT1);

        t1.Delay = 0;
        pn.Transitions.add(t1);

        // -------------------------------------------

        System.out.println("InversorEx2 started \n ------------------------------");
        System.out.println("Example: Calculate outputs x3 and x4");
        System.out.println("Given: x1 = 0.3, x2 = 0.7, w1 = 2, w2 = 3");
        System.out.println("\nStep 1: Multiply each variable by coefficient:");
        System.out.println("  x'1 = x1 * w1 = 0.3 * 2 = 0.6");
        System.out.println("  x'2 = x2 * w2 = 0.7 * 3 = 2.1 => clamped to 1.0");
        System.out.println("\nStep 2: Apply FLRS table to get x3 and x4");
        System.out.println("----------------------------------------------");

        pn.Delay = 3000;
        // pn.Start();

        PetriNetWindow frame = new PetriNetWindow(false);
        frame.petriNet = pn;
        frame.setVisible(true);
    }
}




