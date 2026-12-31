"""Áp một thay đổi lên một bản mã. Cách gọi: thay_doi.py <if|giao-dien> <them|xoa>"""
import pathlib, sys
ban, viec = sys.argv[1:]
MA, KT = pathlib.Path('src/main/java/khuyenmai'), pathlib.Path('src/test/java/khuyenmai')

def sua(tep, cu, moi):
    s = tep.read_text(encoding='utf-8')
    assert s.count(cu) == 1, tep
    tep.write_text(s.replace(cu, moi), encoding='utf-8', newline='\n')

if ban == 'if' and viec == 'them':
    sua(MA / 'TinhGia.java', '        return Math.max(0', '''        if (don.hang().equals("VANG")) {
            giam = Math.max(giam, don.tong() * 15 / 100);
        }
        return Math.max(0''')
    s = (KT / 'TinhGiaTest.java').read_text(encoding='utf-8').rstrip()
    (KT / 'TinhGiaTest.java').write_text(s[:-1] + '''
    @Test
    void giamTheoHang() {
        assertThat(tinhGia.tongSauGiam(new DonHang(1_000_000, "VANG"))).isEqualTo(850_000);
    }
}
''', encoding='utf-8', newline='\n')
elif ban == 'if':
    sua(MA / 'TinhGia.java', '''        if (don.tong() >= 300_000) {
            giam = Math.max(giam, 50_000);
        }
''', '')
    sua(KT / 'TinhGiaTest.java', '''
    @Test
    void giamCoDinh() {
        assertThat(tinhGia.tongSauGiam(new DonHang(300_000, "THUONG"))).isEqualTo(250_000);
    }
''', '')
elif viec == 'them':
    for d in (MA / 'GiamPhanTram.java', KT / 'GiamPhanTramTest.java'):
        s = d.read_text(encoding='utf-8').replace('GiamPhanTram', 'GiamTheoHang')
        s = s.replace('don.tong() >= 500_000', 'don.hang().equals("VANG")').replace('* 10 /', '* 15 /')
        s = s.replace('"THUONG"', '"VANG"').replace('100_000', '150_000')
        d.with_name(d.name.replace('GiamPhanTram', 'GiamTheoHang')).write_text(s, encoding='utf-8', newline='\n')
else:
    (MA / 'GiamCoDinh.java').unlink()
    (KT / 'GiamCoDinhTest.java').unlink()
