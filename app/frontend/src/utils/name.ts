// 玩家名稱的檢查工具

/**
 * 找出重複的玩家名稱
 * 規則（和後端一致）：先去掉頭尾空白，分大小寫比對（Amy 和 amy 是不同人），空白的不算
 *
 * @param names 每個輸入框的內容
 * @returns 每個位置是否重複（true 代表這一格和別格同名），長度和 names 相同
 */
export function findDuplicateNames(names: string[]): boolean[] {
  // 1. 先算出每個名字出現幾次（Map 就像 Java 的 HashMap）
  const countMap = new Map<string, number>();
  names
    .map((name) => name.trim())
    .filter((name) => name !== '')
    .forEach((name) => countMap.set(name, (countMap.get(name) ?? 0) + 1));

  // 2. 出現超過 1 次的就是重複
  return names.map((name) => (countMap.get(name.trim()) ?? 0) > 1);
}
