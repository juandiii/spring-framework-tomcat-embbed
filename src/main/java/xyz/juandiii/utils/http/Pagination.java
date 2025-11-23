package xyz.juandiii.utils.http;

public class Pagination {
  private int page;
  private int limit;
  private boolean more;

  public Pagination(int page, int limit, boolean more) {
    this.page = page;
    this.limit = limit;
    this.more = more;
  }

  public static Pagination pagination(int page, int limit, Boolean more) {
    return new Pagination(page, limit, more);
  }

  public int getPage() {
    return page;
  }

  public Pagination setPage(int page) {
    this.page = page;
    return this;
  }

  public int getLimit() {
    return limit;
  }

  public Pagination setLimit(int limit) {
    this.limit = limit;
    return this;
  }

  public boolean isMore() {
    return more;
  }

  public Pagination setMore(boolean more) {
    this.more = more;
    return this;
  }
}
