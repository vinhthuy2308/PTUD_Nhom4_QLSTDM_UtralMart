package DTO;

import Entity.UuDai;
import java.util.List;
import java.util.Map;

public record DuLieuUuDai(List<UuDai> danhSach, Map<String, Integer> luotCuaKhach) {
    public DuLieuUuDai { danhSach = List.copyOf(danhSach); luotCuaKhach = Map.copyOf(luotCuaKhach); }
}
