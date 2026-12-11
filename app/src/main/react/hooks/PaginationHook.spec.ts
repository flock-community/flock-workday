import { act, renderHook } from '@testing-library/react';
import { useClientPagination } from './PaginationHook';

const numbers = (count: number) => Array.from({ length: count }, (_, i) => i);

describe('useClientPagination', () => {
  it('shows the first page of the items', () => {
    const { result } = renderHook(() => useClientPagination(numbers(12), 5));

    expect(result.current.page).toBe(0);
    expect(result.current.pageItems).toEqual([0, 1, 2, 3, 4]);
    expect(result.current.paginationProps).toMatchObject({
      currentPage: 1,
      numberOfItems: 12,
      itemsPerPage: 5,
    });
  });

  it('moves to another page', () => {
    const { result } = renderHook(() => useClientPagination(numbers(12), 5));

    act(() => result.current.paginationProps.changePageCb(2));

    expect(result.current.page).toBe(2);
    expect(result.current.pageItems).toEqual([10, 11]);
    expect(result.current.paginationProps.currentPage).toBe(3);
  });

  it('goes back to the last page with items when the list shrinks', () => {
    const { result, rerender } = renderHook(
      ({ items }) => useClientPagination(items, 5),
      { initialProps: { items: numbers(11) } },
    );

    act(() => result.current.setPage(2));
    expect(result.current.pageItems).toEqual([10]);

    rerender({ items: numbers(10) });

    expect(result.current.page).toBe(1);
    expect(result.current.pageItems).toEqual([5, 6, 7, 8, 9]);
  });

  it('has no items while the list is not loaded', () => {
    const { result } = renderHook(() => useClientPagination(undefined, 5));

    expect(result.current.page).toBe(0);
    expect(result.current.pageItems).toEqual([]);
    expect(result.current.paginationProps.numberOfItems).toBe(0);
  });
});
