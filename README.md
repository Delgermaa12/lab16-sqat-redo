# Лаб 16 — Тасалбарын үнийн тест ба засвар

Оюутан: О.Дэлгэрмаа
Оюутны код: B232270024

GitHub: https://github.com/Delgermaa12/lab16-sqat-redo

## Орчны хувилбар

```text
openjdk version "17.0.19" 2026-04-21
OpenJDK Runtime Environment (build 17.0.19+10-1-deb12u2-Debian)
OpenJDK 64-Bit Server VM (build 17.0.19+10-1-deb12u2-Debian, mixed mode, sharing)
Apache Maven 3.9.9
Maven home: /usr/share/maven
Java version: 17.0.19, vendor: Debian, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "6.12.122+deb13-amd64", arch: "amd64"
```

Командын гаралт: [`results/versions.txt`](./results/versions.txt).

## Тестийн дизайн ба урсгал

EP, BVA, JUnit төлөвлөгөө: [`test-design.md`](./test-design.md). Дизайн тестийн өөрчлөлтөөс өмнө тусдаа commit-д орж, PR #1-ийн эхний commit болсон. Эхний 8 тестийг хадгалж, 18 boundary өгөгдөл/нэмэлт нөхцөл нэмж нийт 26 тесттэй болгосон. Анхны тестийн run 4 шалгалтаар улаан болсон; [GitHub Checks дээрх failed run](https://github.com/Delgermaa12/lab16-sqat-redo/actions/runs/50647530257) нь test-only commit `1581f3a`-д хамаарна. 3 production алдааг тус бүрийн source-only commit-оор зассаны дараа [CI ногоон болсон](https://github.com/Delgermaa12/lab16-sqat-redo/actions/runs/50648086650). Локал гаралт: [`results/mvn-test-red.txt`](./results/mvn-test-red.txt), [`results/mvn-verify-fixed.txt`](./results/mvn-verify-fixed.txt).

## Илэрсэн алдаа

| № | Starter код дахь мөр, алдаа | Төрөл | Спецификацийн дагуу | Барьсан тест ба улаан гаралт |
|---|-----------------------------|-------|---------------------|-------------------------------|
| 1 | `TicketPricing.java:36` — `age <= 6` нь 6-г үнэгүй ангилсан | Зааг / off-by-one | 6 нас хүүхдийн үнэ 5000 | `basePriceAtChildBoundaries`: `expected: <5000> but was: <0>` |
| 2 | `TicketPricing.java:42` — ахмадын нөхцөл `age > 65` | Зааг / off-by-one | 65 наснаас 4000 төгрөг | `basePriceAtSeniorBoundaries`: `expected: <4000> but was: <10000>` |
| 3 | `TicketPricing.java:55` — weekend нэмэгдэл 5% (`price / 20`) | Тооцоолол / тогтмол хувь | Суурь үнэд 20% нэмнэ | `finalPriceAtWeekendBoundary`: `expected: <12000> but was: <10500>`; `groupDiscountFollowsWeekendIncrease`: `expected: <10200> but was: <8925>` |

Алдаа 3 хоёр тестийг унагасан ч нэг кодын байрлалын нэг алдаа. Засварын commit бүр зөвхөн `src/main` дахь кодыг өөрчилсөн.

## Coverage ба mutation

Starter-ын JaCoCo үр дүн `LINE_MISSED=0`, `LINE_COVERED=18` буюу 100% мөрийн хамралттай: [`results/jacoco-start.csv`](./results/jacoco-start.csv). Засварын дараах эхний verify 26 тестийг алдаагүй ажиллуулж, Checkstyle болон JaCoCo-ийн 80%-ийн хаалгыг давсан. Нэмэлт random-search шалгалттай verify 27 тестийг алдаагүй ажиллуулсан: [`results/mvn-verify-optional.txt`](./results/mvn-verify-optional.txt).

| Run | Generated | Killed | Score | Нотолгоо |
|-----|----------:|-------:|------:|----------|
| Starter-ын 8 тест | 31 | 23 | 74% | [`results/pit-start.txt`](./results/pit-start.txt) |
| Boundary тестийн дараах эхний хэмжилт | 32 | 32 | 100% | [`results/pit-before.txt`](./results/pit-before.txt) |
| Дахин хэмжсэн үр дүн | 32 | 32 | 100% | [`results/pit-after.txt`](./results/pit-after.txt) |

`pit-before` нь нэмэлт random-search тестээс өмнөх boundary suite-ийн хэмжилт; `pit-after` нь нэмэлт тест орсны дараах хэмжилт. Production код өөрчлөгдөөгүй, PIT-ийн 32 мутант хоёр хэмжилтэд бүгд алуулсан. Boundary тестүүдийн эхний хэмжилтэд surviving мутант 0 байсан тул нэмэлт random-search тест нь mutation score өсгөхөд шаардлагатай байсандаа биш, сонголтот property-based даалгаврыг гүйцэтгэхээр нэмэгдсэн. Starter-ын scan 31 мутант гаргасан бол зассан кодын scan 32 гаргасан; PIT-ийн тайланд Math mutator 4-өөс 5 болж, бусад мутаторын үүсгэсэн тоо ижил байна. Weekend илэрхийлэл `price * 20 / 100` болсон кодын хэмжилтэд энэ нэмэлт Math mutant орсон. PIT-ийн дэлгэрэнгүй тайланд `groupSize >= 10`-ийн changed-conditional-boundary мутант `groupDiscountWeekday()` тестээр алуулсан; `finalPriceAtGroupDiscountBoundary` 1, 9, 10 хүний утгаар босгыг нэмж шууд шалгана. Weekend нэмэгдлийн `+` мутантыг `weekendCostsMore()` алсан; үржүүлэх/хуваах мутантуудыг `finalPriceAtWeekendBoundary`-ийн яг үнийн assertion алсан.

## GitHub ба review

- [PR #1 — тест, улаан CI, source-only засварууд](https://github.com/Delgermaa12/lab16-sqat-redo/pull/1) — merged.
- [PR #2 — mutation болон тайлан](https://github.com/Delgermaa12/lab16-sqat-redo/pull/2) — нээлттэй; Actions-ийн `build` job account billing lock-оос шалтгаалан ажиллаагүй, merge хүлээгдэж байна.
- `main` ruleset нь PR, `build` status check шаарддаг; approvals 0, bypass хоосон, force push/deletion хориглосон.
- Шууд push татгалзсан нотолгоо: [`results/direct-push-rejected.txt`](./results/direct-push-rejected.txt).
- PR #1-ийн self-review: [correctness/BVA](https://github.com/Delgermaa12/lab16-sqat-redo/pull/1#discussion_r4993872886) болон [test interaction](https://github.com/Delgermaa12/lab16-sqat-redo/pull/1#discussion_r4993893482) чиглэлийн 2 inline comment.
- Бөглөсөн review checklist: [`review-checklist.md`](./review-checklist.md).

## Нэмэлт туршилтууд

Javadoc спецификацад тулгуурлан AI-аар `basePrice(5)=0`, `basePrice(6)=5000`, `basePrice(65)=4000`, `finalPrice(30,true,10)=10200` гэсэн дөрвөн тестийн жишээ үүсгэв. Эдгээр нь өөрийн BVA-ийн 5/6 насны зааг, 65 насны ангилал, амралтын өдөр ба бүлгийн хөнгөлөлтийн дарааллын шалгалттай давхцаж, гурван илэрсэн алдааг барихад хүрэлцэнэ. AI-ийн багцад -1/121 нас, 17/18 болон 120/121 насны зааг, groupSize 0/1 ба 9/10-ын шалгалтууд байгаагүй. Өөрийн BVA эдгээрийг нэмэлтээр хамарсан тул илүү бүрэн байв. Иймээс AI-аас гарсан жишээг шууд хуулалгүй спецификацийн бүх заагтай тулгаж шалгах шаардлагатай.

Property-based сонголтоор `Random(1600L)` seed-тэй 1,000 давталтаар зөвшөөрөгдөх нас, weekend төлөв, бүлгийн хэмжээг шалгав. Үнэ сөрөг биш, амралтын өдрийн үнэ ажлын өдрийнхөөс бага биш, 10-аас дээш хүний хөнгөлөлттэй үнэ 9 хүний хөнгөлөлтгүй үнээс их биш байх шинжүүдийг шалгасан.

## Дүгнэлт

EP нь оролтын насыг хүлээгдэх үнээрээ ангилахад тусалсан. BVA-ийн 5/6 тест хүүхэд ба багачуудын заагийн алдааг барьсан. 64/65 заагийн шалгалт ахмадын үнийг яг 65 наснаас хэрэглэхийг баталсан. Weekend-ийн яг үнийг шалгах тест 20%-ийн нэмэгдлийг хэмжээгээр нь шалгасан. Weekend болон бүлгийн хөнгөлөлтийг хамтад нь шалгаснаар тооцооллын дараалал баталгаажсан. Эхний 8 тест дундах насны утгуудыг сонгож, weekend-ийн зөвхөн өсөх эсэхийг шалгасан тул эдгээр алдааг алдаж байсан. 100% мөрийн хамралт кодын мөрүүд ажилласныг харуулсан болохоос утга зөв гэдгийг батлаагүй. Эхний PIT score 74% байсан бол boundary тестийн дараа 32/32 мутант алуулсан. Иймээс бодит хөгжүүлэлтэд спецификациас EP/BVA гаргаж, mutation болон CI-г нэмэлт нотолгоо болгон ашиглах нь зүйтэй.
