package xyz.juandiii.utils.http;


public class RestRequest {
    private final Integer page;
    private final Integer limit;

    public RestRequest(Integer page, Integer limit) {
        this.page = page;
        this.limit = limit;
    }

    public int getPage() {
        try {
            return (page > 0 ? page - 1 : 0);
        } catch (NullPointerException ex) {
            return 0;
        }
    }

    public int getLimit() {
        try {
            return (limit > 0 ? limit : 10);
        } catch (NullPointerException ex) {
            return 10;
        }
    }

}

