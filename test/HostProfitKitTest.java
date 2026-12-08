import com.pmdeveloper.profitkit.OoxmlWriter;
import com.pmdeveloper.profitkit.ProfitCore;
import java.io.File;
import java.util.*;

public class HostProfitKitTest {
    public static void main(String[] args) throws Exception {
        // 1. Shopee profit math verification
        ProfitCore.Preset sp = ProfitCore.presetFor(ProfitCore.Platform.SHOPEE);
        ProfitCore.CalcResult res = ProfitCore.calculate(399, 20, 145, 22, 45, sp.commissionPct, sp.paymentPct, sp.affPct, sp.vatPct);
        assert Math.abs(res.netRevenue - 379.0) < 0.01 : "Net revenue mismatch";
        assert res.netProfit > 100.0 && res.marginPct > 25.0 : "Profit calc wrong: " + res.netProfit;
        assert res.breakEvenRoas > 1.5 && res.breakEvenRoas < 4.0 : "ROAS mismatch: " + res.breakEvenRoas;

        // 2. Price for 20% target margin verification
        ProfitCore.CalcResult atMin = ProfitCore.calculate(res.minPrice20Pct, 0, 145, 22, 45, sp.commissionPct, sp.paymentPct, sp.affPct, sp.vatPct);
        assert Math.abs(atMin.marginPct - 20.0) < 0.2 : "20% min price solver off: " + atMin.marginPct;

        // 3. Pure-Java .xlsx workbook generation
        File out = File.createTempFile("profitkit_", ".xlsx");
        OoxmlWriter.writeWorkbook(out, "Margin", Arrays.asList(
            Arrays.asList("Platform", "SKU", "Net Profit"),
            Arrays.asList("SHOPEE", "SKU-1", "118.42")
        ));
        assert out.exists() && out.length() > 800 : "XLSX export missing/tiny";
        out.delete();

        System.out.println("HostProfitKitTest: ALL 3 TESTS PASSED");
    }
}
