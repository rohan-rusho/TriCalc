package com.baiduri.app;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText inputSideA, inputSideB, inputSideC, inputAngleA, inputAngleB, inputAngleC;
    private AppCompatButton btnSolveTriangle, btnCopyTriangle, btnShareTriangle, btnResetTriCalc;
    private CardView resultCardTriCalc;
    private TextView textTriangleResult;
    private String triangleResultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputSideA = findViewById(R.id.inputSideA);
        inputSideB = findViewById(R.id.inputSideB);
        inputSideC = findViewById(R.id.inputSideC);
        inputAngleA = findViewById(R.id.inputAngleA);
        inputAngleB = findViewById(R.id.inputAngleB);
        inputAngleC = findViewById(R.id.inputAngleC);
        btnSolveTriangle = findViewById(R.id.btnSolveTriangle);
        btnCopyTriangle = findViewById(R.id.btnCopyTriangle);
        btnShareTriangle = findViewById(R.id.btnShareTriangle);
        btnResetTriCalc = findViewById(R.id.btnResetTriCalc);
        resultCardTriCalc = findViewById(R.id.resultCardTriCalc);
        textTriangleResult = findViewById(R.id.textTriangleResult);

        btnSolveTriangle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                solveTriangle();
            }
        });

        btnCopyTriangle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyTriangleResult();
            }
        });

        btnShareTriangle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareTriangleResult();
            }
        });

        btnResetTriCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetAll();
            }
        });
    }

    private void solveTriangle() {
        String sA = inputSideA.getText().toString().trim();
        String sB = inputSideB.getText().toString().trim();
        String sC = inputSideC.getText().toString().trim();
        String aA = inputAngleA.getText().toString().trim();
        String aB = inputAngleB.getText().toString().trim();
        String aC = inputAngleC.getText().toString().trim();

        int filled = 0;
        if (!TextUtils.isEmpty(sA)) filled++;
        if (!TextUtils.isEmpty(sB)) filled++;
        if (!TextUtils.isEmpty(sC)) filled++;
        if (!TextUtils.isEmpty(aA)) filled++;
        if (!TextUtils.isEmpty(aB)) filled++;
        if (!TextUtils.isEmpty(aC)) filled++;

        if (filled < 3) {
            Toast.makeText(this, "Please enter any 3 values (sides/angles).", Toast.LENGTH_SHORT).show();
            return;
        }

        double sideA = TextUtils.isEmpty(sA) ? -1 : Double.parseDouble(sA);
        double sideB = TextUtils.isEmpty(sB) ? -1 : Double.parseDouble(sB);
        double sideC = TextUtils.isEmpty(sC) ? -1 : Double.parseDouble(sC);
        double angleA = TextUtils.isEmpty(aA) ? -1 : Double.parseDouble(aA);
        double angleB = TextUtils.isEmpty(aB) ? -1 : Double.parseDouble(aB);
        double angleC = TextUtils.isEmpty(aC) ? -1 : Double.parseDouble(aC);

        Triangle triangle = TriangleSolver.solve(sideA, sideB, sideC, angleA, angleB, angleC);

        if (triangle == null) {
            Toast.makeText(this, "Invalid or ambiguous inputs.", Toast.LENGTH_SHORT).show();
            return;
        }

        triangleResultText = String.format(
                "Sides: a=%.3f, b=%.3f, c=%.3f\nAngles: A=%.2f°, B=%.2f°, C=%.2f°\nArea: %.3f\nPerimeter: %.3f",
                triangle.a, triangle.b, triangle.c, triangle.A, triangle.B, triangle.C, triangle.area, triangle.perimeter
        );
        textTriangleResult.setText(triangleResultText);
        resultCardTriCalc.setVisibility(View.VISIBLE);
        btnCopyTriangle.setVisibility(View.VISIBLE);
        btnShareTriangle.setVisibility(View.VISIBLE);
    }

    private void copyTriangleResult() {
        if (!TextUtils.isEmpty(triangleResultText)) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Triangle Result", triangleResultText);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Result copied to clipboard", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareTriangleResult() {
        if (!TextUtils.isEmpty(triangleResultText)) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, triangleResultText);
            startActivity(Intent.createChooser(shareIntent, "Share Triangle Result"));
        }
    }

    private void resetAll() {
        inputSideA.setText("");
        inputSideB.setText("");
        inputSideC.setText("");
        inputAngleA.setText("");
        inputAngleB.setText("");
        inputAngleC.setText("");
        resultCardTriCalc.setVisibility(View.GONE);
        btnCopyTriangle.setVisibility(View.GONE);
        btnShareTriangle.setVisibility(View.GONE);
        triangleResultText = "";
    }

    public static class Triangle {
        public double a, b, c, A, B, C, area, perimeter;
        public Triangle(double a, double b, double c, double A, double B, double C, double area, double perimeter) {
            this.a = a; this.b = b; this.c = c; this.A = A; this.B = B; this.C = C; this.area = area; this.perimeter = perimeter;
        }
    }

    public static class TriangleSolver {
        public static Triangle solve(double a, double b, double c, double A, double B, double C) {
            int sides = (a > 0 ? 1 : 0) + (b > 0 ? 1 : 0) + (c > 0 ? 1 : 0);
            int angles = (A > 0 ? 1 : 0) + (B > 0 ? 1 : 0) + (C > 0 ? 1 : 0);

            // SSS
            if (sides == 3) {
                if (!isTriangleValid(a, b, c)) return null;
                double[] anglesArr = lawOfCosinesAngles(a, b, c);
                A = anglesArr[0]; B = anglesArr[1]; C = anglesArr[2];
            }
            // AAA
            else if (angles == 3) {
                // Cannot solve without at least one side
                return null;
            }
            // 2 sides & 1 angle (SAS, SSA)
            else if (sides == 2 && angles == 1) {
                if (A > 0 && a > 0 && b > 0) { // a,b,A
                    double sinA = Math.sin(Math.toRadians(A));
                    B = Math.toDegrees(Math.asin(b * sinA / a));
                    C = 180.0 - A - B;
                    c = lawOfSinesSide(a, A, C);
                    if (!isTriangleValid(a, b, c)) return null;
                    return buildTriangle(a, b, c, A, B, C);
                }
                if (B > 0 && b > 0 && c > 0) { // b,c,B
                    double sinB = Math.sin(Math.toRadians(B));
                    C = Math.toDegrees(Math.asin(c * sinB / b));
                    A = 180.0 - B - C;
                    a = lawOfSinesSide(b, B, A);
                    if (!isTriangleValid(a, b, c)) return null;
                    return buildTriangle(a, b, c, A, B, C);
                }
                if (C > 0 && c > 0 && a > 0) { // c,a,C
                    double sinC = Math.sin(Math.toRadians(C));
                    A = Math.toDegrees(Math.asin(a * sinC / c));
                    B = 180.0 - C - A; // <--- FIXED: now it's just assignment, not declaration
                    b = lawOfSinesSide(c, C, B);
                    if (!isTriangleValid(a, b, c)) return null;
                    return buildTriangle(a, b, c, A, B, C);
                }
                // SAS
                if (A > 0 && b > 0 && c > 0) {
                    a = lawOfCosinesSide(b, c, A);
                    double[] anglesArr = lawOfCosinesAngles(a, b, c);
                    A = anglesArr[0]; B = anglesArr[1]; C = anglesArr[2];
                }
                else if (B > 0 && a > 0 && c > 0) {
                    b = lawOfCosinesSide(a, c, B);
                    double[] anglesArr = lawOfCosinesAngles(a, b, c);
                    A = anglesArr[0]; B = anglesArr[1]; C = anglesArr[2];
                }
                else if (C > 0 && a > 0 && b > 0) {
                    c = lawOfCosinesSide(a, b, C);
                    double[] anglesArr = lawOfCosinesAngles(a, b, c);
                    A = anglesArr[0]; B = anglesArr[1]; C = anglesArr[2];
                }
            }
            // 1 side & 2 angles (AAS or ASA)
            else if (sides == 1 && angles == 2) {
                if (A < 0) A = 180.0 - B - C;
                if (B < 0) B = 180.0 - A - C;
                if (C < 0) C = 180.0 - A - B;
                // Law of Sines to get other sides
                if (a > 0) {
                    b = a * Math.sin(Math.toRadians(B)) / Math.sin(Math.toRadians(A));
                    c = a * Math.sin(Math.toRadians(C)) / Math.sin(Math.toRadians(A));
                } else if (b > 0) {
                    a = b * Math.sin(Math.toRadians(A)) / Math.sin(Math.toRadians(B));
                    c = b * Math.sin(Math.toRadians(C)) / Math.sin(Math.toRadians(B));
                } else if (c > 0) {
                    a = c * Math.sin(Math.toRadians(A)) / Math.sin(Math.toRadians(C));
                    b = c * Math.sin(Math.toRadians(B)) / Math.sin(Math.toRadians(C));
                }
            } else {
                return null;
            }

            if (!isTriangleValid(a, b, c)) return null;
            return buildTriangle(a, b, c, A, B, C);
        }

        private static Triangle buildTriangle(double a, double b, double c, double A, double B, double C) {
            double s = (a + b + c) / 2.0;
            double area = Math.sqrt(s * (s - a) * (s - b) * (s - c));
            double perimeter = a + b + c;
            return new Triangle(a, b, c, A, B, C, area, perimeter);
        }

        private static boolean isTriangleValid(double a, double b, double c) {
            return (a + b > c) && (a + c > b) && (b + c > a) && a > 0 && b > 0 && c > 0;
        }

        private static double[] lawOfCosinesAngles(double a, double b, double c) {
            double A = Math.toDegrees(Math.acos((b * b + c * c - a * a) / (2.0 * b * c)));
            double B = Math.toDegrees(Math.acos((a * a + c * c - b * b) / (2.0 * a * c)));
            double C = 180.0 - A - B;
            return new double[]{A, B, C};
        }

        private static double lawOfCosinesSide(double b, double c, double A) {
            return Math.sqrt(b * b + c * c - 2 * b * c * Math.cos(Math.toRadians(A)));
        }

        private static double lawOfSinesSide(double knownSide, double knownAngle, double unknownAngle) {
            return knownSide * Math.sin(Math.toRadians(unknownAngle)) / Math.sin(Math.toRadians(knownAngle));
        }
    }
}