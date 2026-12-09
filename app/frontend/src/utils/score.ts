// 分數相關的小工具（純函式，不碰畫面，類似後端的工具類別）
import type { LossItem } from '@/types/api';

/** 輸分上限，和後端 LossItemRequest 的 @Max 一致 */
const MAX_LOSS = 100000;

/**
 * 依分數回傳要用的 CSS class：輸（負數）紅色、贏（正數）綠色、0 不加顏色
 * text-error、text-success 是 Vuetify 內建的 class，顏色跟著主題（淺色 / 深色）走
 */
export function scoreClass(score: number): string {
  if (score < 0) {
    return 'text-error';
  }
  if (score > 0) {
    return 'text-success';
  }
  return '';
}

/**
 * 檢查使用者輸入的輸分，規則和後端 Big2ScoreCalculator 相同：
 * 1. 剛好一位留空（贏家）
 * 2. 其他人填 1～100000 的整數
 *
 * @param inputs 每位玩家輸入框的內容（字串）
 * @returns 錯誤訊息；沒有錯誤時回傳 null
 */
export function validateLosses(inputs: string[]): string | null {
  // 1. 留空的人數必須剛好 1 位
  const winnerCount = inputs.filter((value) => value.trim() === '').length;
  if (winnerCount !== 1) {
    return '贏家（輸分留空）必須剛好一位';
  }
  // 2. 有填的必須是 1～100000 的整數
  const hasInvalid = inputs
    .filter((value) => value.trim() !== '')
    .some((value) => {
      const loss = Number(value);
      return !Number.isInteger(loss) || loss < 1 || loss > MAX_LOSS;
    });
  if (hasInvalid) {
    return `輸分必須是 1～${MAX_LOSS} 的整數`;
  }
  return null;
}

/**
 * 把輸入框的內容轉成 API 要的格式：留空 → null（贏家），其他 → 數字
 *
 * @param playerIds 玩家 id（順序和 inputs 相同）
 * @param inputs    每位玩家輸入框的內容
 */
export function toLossItems(playerIds: number[], inputs: string[]): LossItem[] {
  return playerIds.map((playerId, index) => {
    const value = (inputs[index] ?? '').trim();
    return { playerId, loss: value === '' ? null : Number(value) };
  });
}

/** 排名後的一筆資料：原本的資料再加上名次 */
export type Ranked<T> = T & { rank: number };

/**
 * 依分數由高到低排序，並算出名次
 * 同分同名次，下一名跳號（例如 1、1、3），同分時 id 小的排前面
 *
 * @param items 要排名的資料（不會被修改）
 * @param scoreOf 從一筆資料取出分數的方法
 */
export function rankByScore<T extends { id: number }>(
  items: T[],
  scoreOf: (item: T) => number,
): Ranked<T>[] {
  // [...items] 先複製一份再排序，避免改到原本的陣列（類似 new ArrayList<>(list)）
  const sorted = [...items].sort((a, b) => scoreOf(b) - scoreOf(a) || a.id - b.id);
  return sorted.map((item) => {
    // 名次 = 第一個同分的人排在第幾個（同分的人都拿到同一個名次）
    const rank = sorted.findIndex((other) => scoreOf(other) === scoreOf(item)) + 1;
    return { ...item, rank };
  });
}

/**
 * 依 id 由小到大排序（不修改原本的陣列）
 */
export function sortById<T>(items: T[], idOf: (item: T) => number): T[] {
  return [...items].sort((a, b) => idOf(a) - idOf(b));
}
