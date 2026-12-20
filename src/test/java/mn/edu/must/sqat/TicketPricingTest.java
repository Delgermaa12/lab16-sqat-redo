package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * ЭХЛЭЛИЙН тестүүд — ангиудын ДУНДААС авсан "аюулгүй" утгууд.
 *
 * <p>Эдгээр бүгд ногоон. Гэхдээ Лаб 9, 11-ийн сургамжийг сана:
 * хамралт өндөр, тест ногоон байлаа гээд код зөв гэсэн үг БИШ.
 * Таны ажил: спецификациас ЗААГ утгын тестүүд нэмж зөрүүг илрүүлэх.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        // Лаб 11-ийн 'сул assert'-ын жишээ: чиглэлийг л шалгаж байна, ХЭМЖЭЭГ биш.
        // Спецификаци яг хэд гэж хэлж байгааг тестээр шалгах нь ТАНЫ даалгавар.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    @ParameterizedTest
    @CsvSource({"-1", "121"})
    @DisplayName("basePrice: хүчинтэй насны мужийн гадна exception")
    void basePriceRejectsInvalidAgeBoundaries(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    @ParameterizedTest
    @CsvSource({"0, 0", "5, 0"})
    @DisplayName("basePrice: багачуудын үнийн хоёр зааг")
    void basePriceAtToddlerBoundaries(int age, int expectedPrice) {
        assertEquals(expectedPrice, tp.basePrice(age));
    }

    @ParameterizedTest
    @CsvSource({"6, 5000", "17, 5000"})
    @DisplayName("basePrice: хүүхдийн үнийн хоёр зааг")
    void basePriceAtChildBoundaries(int age, int expectedPrice) {
        assertEquals(expectedPrice, tp.basePrice(age));
    }

    @ParameterizedTest
    @CsvSource({"18, 10000", "64, 10000"})
    @DisplayName("basePrice: том хүний үнийн хоёр зааг")
    void basePriceAtAdultBoundaries(int age, int expectedPrice) {
        assertEquals(expectedPrice, tp.basePrice(age));
    }

    @ParameterizedTest
    @CsvSource({"65, 4000", "120, 4000"})
    @DisplayName("basePrice: ахмадын үнийн хоёр зааг")
    void basePriceAtSeniorBoundaries(int age, int expectedPrice) {
        assertEquals(expectedPrice, tp.basePrice(age));
    }

    @ParameterizedTest
    @CsvSource({"-1", "0"})
    @DisplayName("finalPrice: хүчингүй бүлгийн хэмжээ exception")
    void finalPriceRejectsInvalidGroupSizes(int groupSize) {
        assertThrows(
                IllegalArgumentException.class,
                () -> tp.finalPrice(30, false, groupSize));
    }

    @ParameterizedTest
    @CsvSource({"false, 10000", "true, 12000"})
    @DisplayName("finalPrice: энгийн болон амралтын өдрийн яг үнэ")
    void finalPriceAtWeekendBoundary(boolean weekend, int expectedPrice) {
        assertEquals(expectedPrice, tp.finalPrice(30, weekend, 1));
    }

    @ParameterizedTest
    @CsvSource({"1, 10000", "9, 10000", "10, 8500"})
    @DisplayName("finalPrice: бүлгийн хөнгөлөлтийн 9/10 зааг")
    void finalPriceAtGroupDiscountBoundary(int groupSize, int expectedPrice) {
        assertEquals(expectedPrice, tp.finalPrice(30, false, groupSize));
    }

    @Test
    @DisplayName("finalPrice: бүлгийн хөнгөлөлтийг амралтын нэмэгдлийн дараа тооцно")
    void groupDiscountFollowsWeekendIncrease() {
        assertEquals(10200, tp.finalPrice(30, true, 10));
    }

    @Test
    @DisplayName("finalPrice: random-search property шалгалтууд")
    void randomSearchPricingProperties() {
        Random random = new Random(1600L);
        for (int i = 0; i < 1000; i++) {
            int age = random.nextInt(121);
            boolean weekend = random.nextBoolean();
            int groupSize = random.nextInt(30) + 1;
            int price = tp.finalPrice(age, weekend, groupSize);
            int weekdayPrice = tp.finalPrice(age, false, groupSize);

            assertTrue(price >= 0, "Үнэ сөрөг байж болохгүй");
            assertTrue(
                    tp.finalPrice(age, true, groupSize) >= weekdayPrice,
                    "Амралтын өдрийн үнэ ажлын өдрийнхөөс бага байж болохгүй");
            if (groupSize >= 10) {
                assertTrue(
                        price <= tp.finalPrice(age, weekend, 9),
                        "Бүлгийн хөнгөлөлттэй үнэ хөнгөлөлтгүй үнээс их байж болохгүй");
            }
        }
    }
}
