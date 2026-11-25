package dsa.slidingwindow;

/**
 * 121. Best Time to Buy and Sell Stock
 * https://leetcode.com/problems/best-time-to-buy-and-sell-stock/
 *
 * Pattern:    sliding window
 * Idea:       buy = najjeftiniji dan do sad, sell ide dan po dan. Ako je danas skuplje od cene
 *             kupovine → profit = prices[sell] - prices[buy], pamti max. Ako je jeftinije → buy = sell
 *             (kupi danas). max kreće od 0 (bez kupovine). buy/sell su dani (indeksi), ne cene.
 * Complexity: O(n) vreme, O(1) memorija
 * Solved:     2026-11-25 (20 min)  ·  confidence: 1/3
 */
public class BestTimeToBuyAndSellStock {

    // prices = [7,1,5,3,6,4]  ->  5   (kupi dana 1 po 1, prodaj dana 4 po 6)
    // prices = [7,6,4,3,1]    ->  0   (nema profita, ne kupuješ)
    // Kupuješ JEDNOG dana, prodaješ nekog KASNIJEG dana. Vrati najveći profit (ili 0).
    // 1 <= n <= 10^5, 0 <= prices[i] <= 10^4
    public int maxProfit(int[] prices) {
        int buy = 0;
        int max = 0;

        for(int sell = 1; sell < prices.length; sell++){
            if(prices[sell] > prices[buy]){
                int profit = prices[sell] - prices[buy];
                if(profit > max){
                    max = profit;
                }
            }
            else {
                buy = sell;
            }
        }
        return max;
    }
}
