package DCS_FuzzyLab;

import Components.*;
import DataObjects.DataFuzzy;
import DataOnly.FLRS;
import DataOnly.FV;
import DataOnly.Fuzzy;
import DataOnly.PlaceNameWithWeight;
import Enumerations.FZ;
import Enumerations.LogicConnector;
import Enumerations.TransitionCondition;
import Enumerations.TransitionOperation;

import java.util.ArrayList;

public class AdderSubtractor {
    public static void main(String[] args) {
        PetriNet pn = new PetriNet();
        pn.PetriNetName = "AdderSubtractor";
        pn.NetworkPort = 1082;

        // FLRS Table for Adder/Subtractor (25 entries for 5x5 combinations)
        // Based on Table 3: Adder/Subtractor FLRS Table
        // Rows: x1 (NL, NM, ZR, PM, PL) vs Columns: x2 (NL, NM, ZR, PM, PL)
        // Each entry has two outputs (first for x3=x1+x2, second for x4=x1-x2)
        FLRS flrsAdder = new FLRS(
                // Row NL (x1=NL)
                new FV(FZ.NL, FZ.ZR),  // NL, NL -> (NL, ZR) for (x3, x4)
                new FV(FZ.NL, FZ.NM),  // NL, NM -> (NL, NM)
                new FV(FZ.NL, FZ.NL),  // NL, ZR -> (NL, NL)
                new FV(FZ.NM, FZ.NL),  // NL, PM -> (NM, NL)
                new FV(FZ.ZR, FZ.NL),  // NL, PL -> (ZR, NL)

                // Row NM (x1=NM)
                new FV(FZ.NL, FZ.PM),  // NM, NL -> (NL, PM)
                new FV(FZ.NL, FZ.ZR),  // NM, NM -> (NL, ZR)
                new FV(FZ.NM, FZ.NM),  // NM, ZR -> (NM, NM)
                new FV(FZ.ZR, FZ.NL),  // NM, PM -> (ZR, NL)
                new FV(FZ.PM, FZ.NL),  // NM, PL -> (PM, NL)

                // Row ZR (x1=ZR)
                new FV(FZ.NL, FZ.PL),  // ZR, NL -> (NL, PL)
                new FV(FZ.NM, FZ.PM),  // ZR, NM -> (NM, PM)
                new FV(FZ.ZR, FZ.ZR),  // ZR, ZR -> (ZR, ZR)
                new FV(FZ.PM, FZ.NM),  // ZR, PM -> (PM, NM)
                new FV(FZ.PL, FZ.NL),  // ZR, PL -> (PL, NL)

                // Row PM (x1=PM)
                new FV(FZ.NM, FZ.PL),  // PM, NL -> (NM, PL)
                new FV(FZ.ZR, FZ.PL),  // PM, NM -> (ZR, PL)
                new FV(FZ.PM, FZ.PM),  // PM, ZR -> (PM, PM)
                new FV(FZ.PL, FZ.ZR),  // PM, PM -> (PL, ZR)
                new FV(FZ.PL, FZ.NM),  // PM, PL -> (PL, NM)

                // Row PL (x1=PL)
                new FV(FZ.ZR, FZ.PL),  // PL, NL -> (ZR, PL)
                new FV(FZ.PM, FZ.PL),  // PL, NM -> (PM, PL)
                new FV(FZ.PL, FZ.PL),  // PL, ZR -> (PL, PL)
                new FV(FZ.PL, FZ.PM),  // PL, PM -> (PL, PM)
                new FV(FZ.PL, FZ.ZR)   // PL, PL -> (PL, ZR)
        );

        flrsAdder.Print();

        // Input Places: x1 and x2
        DataFuzzy p1 = new DataFuzzy();
        p1.SetName("x1");
        p1.SetValue(new Fuzzy(0.5F));  // Example value
        pn.PlaceList.add(p1);

        DataFuzzy p2 = new DataFuzzy();
        p2.SetName("x2");
        p2.SetValue(new Fuzzy(0.3F));  // Example value
        pn.PlaceList.add(p2);

        // Output Places: x3 (sum) and x4 (difference)
        DataFuzzy p3 = new DataFuzzy();
        p3.SetName("x3");  // x3 = x1 + x2
        pn.PlaceList.add(p3);

        DataFuzzy p4 = new DataFuzzy();
        p4.SetName("x4");  // x4 = x1 - x2
        pn.PlaceList.add(p4);

        // T1 - Adder/Subtractor Transition ------------------------------------------------
        PetriTransition t1 = new PetriTransition(pn);
        t1.TransitionName = "T1_AdderSubtractor";
        t1.InputPlaceName.add("x1");
        t1.InputPlaceName.add("x2");

        Condition T1Ct1 = new Condition(t1, "x1", TransitionCondition.NotNull);
        Condition T1Ct2 = new Condition(t1, "x2", TransitionCondition.NotNull);
        T1Ct1.SetNextCondition(LogicConnector.AND, T1Ct2);

        GuardMapping grdT1 = new GuardMapping();
        grdT1.condition = T1Ct1;

        // Input weights: w1 = 1, w2 = 1 (as specified in the mathematical model)
        ArrayList<PlaceNameWithWeight> input = new ArrayList<>();
        input.add(new PlaceNameWithWeight("x1", 1F));
        input.add(new PlaceNameWithWeight("x2", 1F));

        // Two outputs: x3 (addition) and x4 (subtraction)
        ArrayList<String> twoOutput = new ArrayList<>();
        twoOutput.add("x3");
        twoOutput.add("x4");

        grdT1.Activations.add(new Activation(t1, flrsAdder, input, TransitionOperation.FLRS, twoOutput));

        t1.GuardMappingList.add(grdT1);

        t1.Delay = 0;
        pn.Transitions.add(t1);

        // -------------------------------------------

        System.out.println("AdderSubtractor started \n ------------------------------");
        System.out.println("x1 = " + p1.Value.Value + ", x2 = " + p2.Value.Value);
        System.out.println("Computing: x3 = x1 + x2, x4 = x1 - x2");
        System.out.println("Mathematical model:");
        System.out.println("  x3 = w1*x1 + w2*x2 (clamped to [-1, 1])");
        System.out.println("  x4 = w1*x1 - w2*x2 (clamped to [-1, 1])");
        System.out.println("----------------------------------------------");

        pn.Delay = 3000;
        // pn.Start();

        PetriNetWindow frame = new PetriNetWindow(false);
        frame.petriNet = pn;
        frame.setVisible(true);
    }
}
