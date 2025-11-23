package xyz.juandiii.utils.http;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public class PaginationData<T> {
  private List<T> data;
  private long recordsTotal;
  private int recordsFiltered;
  private Pagination pagination;

  public PaginationData(List<T> data, long recordsTotal, int page, int limit, long offset) {
    this.data = data;
    this.recordsTotal = recordsTotal;
    this.recordsFiltered = data.size();
    this.pagination = Pagination.pagination(page + 1, limit, (offset + limit) < recordsTotal);
  }

  public static <U> PaginationData<U> of(Page<U> page, PageRequest pageRequest) {
    return new PaginationData<>(page.toList(), page.getTotalElements(), pageRequest.getPageNumber(), pageRequest.getPageSize(), pageRequest.getOffset());
  }

    public List<T> getData() {
        return data;
    }

    public PaginationData<T> setData(List<T> data) {
        this.data = data;
        return this;
    }

    public long getRecordsTotal() {
        return recordsTotal;
    }

    public PaginationData<T> setRecordsTotal(long recordsTotal) {
        this.recordsTotal = recordsTotal;
        return this;
    }

    public int getRecordsFiltered() {
        return recordsFiltered;
    }

    public PaginationData<T> setRecordsFiltered(int recordsFiltered) {
        this.recordsFiltered = recordsFiltered;
        return this;
    }

    public Pagination getPagination() {
        return pagination;
    }

    public PaginationData<T> setPagination(Pagination pagination) {
        this.pagination = pagination;
        return this;
    }
}

