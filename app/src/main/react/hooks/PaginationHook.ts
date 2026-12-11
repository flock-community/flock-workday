import { useState } from 'react';

export type ClientPagination<T> = {
  /** The zero-based page shown, kept within the pages the items fill. */
  page: number;
  setPage: (page: number) => void;
  /** The items on the page shown. */
  pageItems: T[];
  /** The props for `FlockPagination`. */
  paginationProps: {
    currentPage: number;
    numberOfItems: number;
    itemsPerPage: number;
    changePageCb: (page: number) => void;
  };
};

/**
 * Pages a list that is loaded whole, for lists whose endpoint does not page.
 * When the list shrinks, for example after a delete on the last page, the page
 * moves back to the last page that still has items.
 */
export function useClientPagination<T>(
  items: readonly T[] | null | undefined,
  pageSize: number,
): ClientPagination<T> {
  const [requestedPage, setPage] = useState(0);
  const numberOfItems = items?.length ?? 0;
  const lastPage = Math.max(0, Math.ceil(numberOfItems / pageSize) - 1);
  const page = Math.min(requestedPage, lastPage);
  const pageItems = (items ?? []).slice(page * pageSize, (page + 1) * pageSize);

  return {
    page,
    setPage,
    pageItems,
    paginationProps: {
      currentPage: page + 1,
      numberOfItems,
      itemsPerPage: pageSize,
      changePageCb: setPage,
    },
  };
}
