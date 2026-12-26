// ============================================================
// 类型工具
// ============================================================

type EmptyOf<T> = T extends string
	? ''
	: T extends readonly (infer _)[]
		? []
		: T extends ReadonlyMap<any, any> | ReadonlySet<any>
			? never
			: T extends object
				? Record<keyof T, never>
				: never;

type IsEmpty<T> = (T & EmptyOf<T>) | null | undefined;

// ============================================================
// 内部实现
// ============================================================

function isPlainObject(value: unknown): value is Record<string, unknown> {
	if (value === null || typeof value !== 'object') return false;
	const proto = Object.getPrototypeOf(value);
	return proto === Object.prototype || proto === null;
}

function isEmptyImpl(value: unknown): boolean {
	if (value == null) return true;
	if (typeof value === 'string') return value.length === 0;
	if (Array.isArray(value)) return value.length === 0;
	if (value instanceof Map || value instanceof Set) return value.size === 0;
	if (isPlainObject(value)) return Object.keys(value).length === 0;
	return false;
}

// ============================================================
// 工具类
// ============================================================

// eslint-disable-next-line @typescript-eslint/no-extraneous-class
export class Utils {
	/** 禁止实例化：判空是纯函数，不需要实例 */
	private constructor() {
		throw new Error('Utils 是工具类，不可实例化');
	}

	static isEmpty(value: null | undefined): true;
	static isEmpty<T>(value: T | null | undefined): value is IsEmpty<T>;
	static isEmpty(value: unknown): boolean {
		return isEmptyImpl(value);
	}

	static isNotEmpty<T>(value: T | null | undefined): value is T;
	static isNotEmpty(value: unknown): boolean;
	static isNotEmpty(value: unknown): boolean {
		return !isEmptyImpl(value);
	}

	static isNonEmptyArray<T>(arr: T[] | null | undefined): arr is [T, ...T[]] {
		return Array.isArray(arr) && arr.length > 0;
	}

	static isBlankString(s: string | null | undefined): boolean {
		return s == null || s.trim().length === 0;
	}

	static isNil(value: unknown): value is null | undefined {
		return value == null;
	}

	static isNotNil<T>(value: T | null | undefined): value is T {
		return value != null;
	}
}
