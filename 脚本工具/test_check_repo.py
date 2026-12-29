"""Offline regression tests for the board templates."""
import io
import unittest
from contextlib import redirect_stdout

import check_repo


class TemplateTests(unittest.TestCase):
    row = "| [AI 助手模板](shared/助手.md#ai-助手模板) | AI、助手 | 验收 |"
    form = "## AI 助手模板\n\n结果写回原任务。\n\n```text\n入口 …\n验证 …\n```\n"

    def catalog(self, row, form):
        errors = []
        catalog = check_repo.template_catalog(
            {"docs/README.md": row, "docs/shared/助手.md": form}, errors
        )
        return catalog, errors

    def test_form_lookup(self):
        catalog, errors = self.catalog(self.row, "## 如何维护模板\n\n" + self.form)
        self.assertEqual(errors, [])
        for query in ("ai", "助手", "AI助手", "AI 助手模板"):
            with self.subTest(query=query), redirect_stdout(io.StringIO()) as output:
                self.assertEqual(check_repo.show_template(catalog, query), 0)
                self.assertIn("入口 …\n验证 …", output.getvalue())

    def test_feature_directory(self):
        docs = {"功能/README.md": self.row.replace("shared/助手.md", "AI助手/README.md"),
                "功能/AI助手/README.md": self.form}
        errors = []
        catalog = check_repo.template_catalog(docs, errors)
        self.assertEqual(errors, [])
        self.assertEqual(catalog["AI 助手模板"][0], "功能/AI助手/README.md")
        docs["功能/新功能/README.md"] = "# 未登记"
        check_repo.template_catalog(docs, errors)
        self.assertTrue(any("新功能" in problem for problem in errors))

    def test_duplicate_keyword_across_directories(self):
        docs = {"功能/README.md": self.row.replace("shared/助手.md", "AI助手/README.md"),
                "功能/AI助手/README.md": self.form,
                "docs/README.md": self.row.replace("AI 助手", "联调").replace("ai-助手", "联调"),
                "docs/shared/助手.md": self.form.replace("AI 助手", "联调")}
        errors = []
        check_repo.template_catalog(docs, errors)
        self.assertTrue(any("关键词" in problem for problem in errors))

    def test_bad_directory_and_forms(self):
        for row, form in (
            (self.row.replace("#ai-", "#other-"), self.form),
            (self.row.replace("助手.md", "不存在.md"), self.form),
            (self.row, self.form.replace("```text", "```sh")),
            (self.row, self.form.replace("入口 …\n验证 …", " ")),
            (self.row, self.form + self.form),
            (self.row, self.form + self.form.replace("AI 助手", "未登记")),
            (self.row + "\n" + self.row.replace("AI 助手", "测试").replace("ai-助手", "测试"),
             self.form + self.form.replace("AI 助手", "测试")),
        ):
            with self.subTest(row=row, form=form):
                _, errors = self.catalog(row, form)
                self.assertTrue(errors)
